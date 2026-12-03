package cinemex.servicios;

import cinemex.api.CinemexApiClient;
import cinemex.api.PeliculaApi;
import cinemex.dao.CineDAO;
import cinemex.dao.FuncionDAO;
import cinemex.dao.PeliculaDAO;
import cinemex.modelo.Clasificacion;
import cinemex.modelo.EstatusPelicula;
import cinemex.modelo.FormatoFuncion;
import cinemex.modelo.Funcion;
import cinemex.modelo.IdiomaFuncion;
import cinemex.modelo.Pelicula;
import cinemex.modelo.Sala;
import cinemex.util.AlmacenPosters;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Importa al arrancar la cartelera y los proximos estrenos de la API de Cinemex
 * y programa funciones futuras. Es idempotente: solo pide el detalle de las
 * peliculas nuevas y completa horarios donde hagan falta.
 */
public class ServicioImportacionAuto {
    private static final int DIAS = 15;
    private static final int FUNCIONES_POR_PELICULA = 4;
    private static final int[] HORAS = {12, 15, 18, 21};
    private static final int LOTE = 12;
    private static final BigDecimal PRECIO = BigDecimal.valueOf(95);

    private static final ExecutorService HILO = Executors.newSingleThreadExecutor(t -> {
        Thread hilo = new Thread(t, "importacion-cinemex");
        hilo.setDaemon(true);
        return hilo;
    });

    private final CinemexApiClient api = new CinemexApiClient();
    private final PeliculaDAO peliculas = new PeliculaDAO();
    private final FuncionDAO funciones = new FuncionDAO();
    private final CineDAO cines = new CineDAO();

    public CompletableFuture<Resultado> importarTodo() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<Sala> salas = new ArrayList<>();
                for (var cine : cines.listarTodos()) {
                    salas.addAll(cine.getSalas());
                }
                if (salas.isEmpty()) {
                    return Resultado.error("No hay salas configuradas para programar funciones.");
                }

                List<PeliculaApi> catalogo = api.todo().join();
                if (catalogo.isEmpty()) {
                    return Resultado.error("La API no devolvio peliculas para importar.");
                }
                Set<Integer> yaImportadas = peliculas.idsApi();
                List<PeliculaApi> nuevas = new ArrayList<>();
                for (PeliculaApi pelicula : catalogo) {
                    if (!yaImportadas.contains(pelicula.getId())) {
                        nuevas.add(pelicula);
                    }
                }

                AtomicInteger importadas = new AtomicInteger();
                for (int desde = 0; desde < nuevas.size(); desde += LOTE) {
                    int hasta = Math.min(desde + LOTE, nuevas.size());
                    List<PeliculaApi> lote = nuevas.subList(desde, hasta);
                    List<CompletableFuture<PeliculaApi>> detalles = new ArrayList<>();
                    for (PeliculaApi fuente : lote) {
                        detalles.add(api.detalle(fuente.getId()).exceptionally(error -> fuente));
                    }
                    CompletableFuture.allOf(detalles.toArray(CompletableFuture[]::new)).join();
                    for (CompletableFuture<PeliculaApi> detalle : detalles) {
                        importarUna(detalle.join());
                        importadas.incrementAndGet();
                    }
                }

                Map<Integer, Integer> conteos = funciones.contarProximasPorPelicula(DIAS);
                LocalDate hoy = LocalDate.now();
                AtomicInteger creadas = new AtomicInteger();
                List<Pelicula> locales = peliculas.listarTodas();
                for (int i = 0; i < locales.size(); i++) {
                    Pelicula pelicula = locales.get(i);
                    int existentes = conteos.getOrDefault(pelicula.getId(), 0);
                    creadas.addAndGet(programar(pelicula, i, existentes, salas, hoy));
                }

                String mensaje = importadas.get() + " peliculas nuevas, "
                        + (catalogo.size() - importadas.get()) + " ya existian y "
                        + creadas.get() + " funciones programadas.";
                return Resultado.exito(mensaje);
            } catch (CompletionException e) {
                Throwable causa = e.getCause() == null ? e : e.getCause();
                return Resultado.error("No se pudo importar el catalogo: " + causa.getMessage());
            } catch (Exception e) {
                return Resultado.error("No se pudo importar el catalogo: " + e.getMessage());
            }
        }, HILO);
    }

    private void importarUna(PeliculaApi fuente) throws Exception {
        Pelicula pelicula = new Pelicula();
        pelicula.setIdApi(fuente.getId());
        pelicula.setTitulo(cortar(fuente.getTitulo(), 200));
        pelicula.setSinopsis(fuente.getSinopsis());
        pelicula.setDuracion(fuente.getDuracion() > 0 ? fuente.getDuracion() : 90);
        pelicula.setGenero(cortar(fuente.getGeneroPrincipal(), 80));
        pelicula.setDirector(cortar(fuente.getDirector(), 120));
        pelicula.setClasificacion(clasificacion(fuente));
        pelicula.setEstatus(estatus(fuente));
        pelicula.setPosterPath(AlmacenPosters.guardar(fuente.getPosterPath(), fuente.getId()));
        peliculas.insertar(pelicula);
    }

    /** Hasta cuatro horarios futuros, rotando las salas actuales (se permite traslape). */
    private int programar(Pelicula pelicula, int indice, int existentes, List<Sala> salas,
                          LocalDate hoy) throws Exception {
        int creadas = 0;
        for (int i = existentes; i < FUNCIONES_POR_PELICULA; i++) {
            LocalDateTime fechaHora = hoy.plusDays(i + 1L).atTime(HORAS[i % HORAS.length], 0);
            if (!fechaHora.isAfter(LocalDateTime.now())) {
                continue;
            }
            Sala sala = salas.get((indice + i) % salas.size());
            Funcion funcion = new Funcion(0, pelicula, sala, fechaHora,
                    IdiomaFuncion.SUBTITULADA, FormatoFuncion.DOS_D, PRECIO);
            funciones.insertar(funcion);
            creadas++;
        }
        return creadas;
    }

    private Clasificacion clasificacion(PeliculaApi fuente) {
        String texto = fuente.getClasificacion();
        if (texto == null || texto.isBlank()) {
            return fuente.isAdulto() ? Clasificacion.C : Clasificacion.B;
        }
        String valor = texto.trim().toUpperCase(Locale.ROOT);
        try {
            return Clasificacion.valueOf(valor);
        } catch (IllegalArgumentException ignorado) {
            // La API tambien usa clasificaciones de la API: se traducen a la escala local.
        }
        return switch (valor) {
            case "PG" -> Clasificacion.A;
            case "PG-13", "PG13", "TV-14" -> Clasificacion.B15;
            case "R" -> Clasificacion.C;
            case "NC-17", "D", "ADULT" -> Clasificacion.D;
            case "AA", "TV-Y7" -> Clasificacion.AA;
            default -> Clasificacion.B;
        };
    }

    private EstatusPelicula estatus(PeliculaApi fuente) {
        String fecha = fuente.getFechaEstreno();
        if (fecha != null && fecha.length() >= 10) {
            try {
                if (LocalDate.parse(fecha.substring(0, 10)).isAfter(LocalDate.now())) {
                    return EstatusPelicula.PROXIMAMENTE;
                }
            } catch (Exception ignorado) {
                // Fecha no reconocible: se deja en cartelera.
            }
        }
        return EstatusPelicula.EN_CARTELERA;
    }

    private String cortar(String texto, int longitud) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= longitud ? texto : texto.substring(0, longitud);
    }
}
