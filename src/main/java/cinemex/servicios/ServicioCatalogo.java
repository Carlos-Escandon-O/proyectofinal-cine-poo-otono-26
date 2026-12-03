package cinemex.servicios;

import cinemex.api.CinemexApiClient;
import cinemex.api.GeneroApi;
import cinemex.api.PeliculaApi;
import cinemex.api.RespuestaApi;
import cinemex.dao.CineDAO;
import cinemex.dao.FuncionDAO;
import cinemex.dao.GeneroDAO;
import cinemex.dao.PeliculaDAO;
import cinemex.modelo.Cine;
import cinemex.modelo.Clasificacion;
import cinemex.modelo.EstatusPelicula;
import cinemex.modelo.FormatoFuncion;
import cinemex.modelo.Funcion;
import cinemex.modelo.IdiomaFuncion;
import cinemex.modelo.Pelicula;
import cinemex.modelo.Sala;
import cinemex.util.AlmacenPosters;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ServicioCatalogo {
    private static final int TAMANO_PAGINA = 20;

    private final PeliculaDAO peliculas = new PeliculaDAO();
    private final CineDAO cines = new CineDAO();
    private final FuncionDAO funciones = new FuncionDAO();
    private final GeneroDAO generos = new GeneroDAO();
    private final CinemexApiClient api = new CinemexApiClient();
    private final ServicioAutenticacion autenticacion;

    public ServicioCatalogo(ServicioAutenticacion autenticacion) {
        this.autenticacion = autenticacion;
    }

    public int getTamanoPagina() { return TAMANO_PAGINA; }

    public boolean esAdministrador() {
        return autenticacion.esAdministrador();
    }

    public Resultado asientosDeSala(int salaId) {
        try {
            return Resultado.exito("Asientos", cines.listarAsientos(salaId));
        } catch (SQLException e) {
            return Resultado.error("No se pudieron consultar los asientos.");
        }
    }

    public Resultado cartelera(int pagina) {
        try {
            int total = peliculas.contarCartelera();
            int paginas = Math.max(1, (int) Math.ceil(total / (double) TAMANO_PAGINA));
            int paginaSegura = Math.min(Math.max(0, pagina), paginas - 1);
            List<Pelicula> lista = peliculas.listarCartelera(TAMANO_PAGINA, paginaSegura * TAMANO_PAGINA);
            return Resultado.exito("Pagina " + (paginaSegura + 1) + " de " + paginas, lista);
        } catch (SQLException e) {
            return Resultado.error("No se pudo consultar la cartelera en MySQL.");
        }
    }

    public int totalPaginasCartelera() {
        try {
            return Math.max(1, (int) Math.ceil(peliculas.contarCartelera() / (double) TAMANO_PAGINA));
        } catch (SQLException e) {
            return 1;
        }
    }

    public Resultado buscarLocal(String texto) {
        try {
            return Resultado.exito("Resultados de la base local", peliculas.buscar(texto == null ? "" : texto.trim()));
        } catch (SQLException e) {
            return Resultado.error("No se pudo buscar en la base local.");
        }
    }

    public Resultado todasLasPeliculas() {
        try {
            return Resultado.exito("Catalogo local", peliculas.listarTodas());
        } catch (SQLException e) {
            return Resultado.error("No se pudo consultar el catalogo local.");
        }
    }

    public Resultado showCines() {
        try {
            return Resultado.exito("Cines", cines.listarTodos());
        } catch (SQLException e) {
            return Resultado.error("No se pudo consultar los cines.");
        }
    }

    public Resultado salasDeCine(int cineId) {
        try {
            return Resultado.exito("Salas", cines.listarSalas(cineId));
        } catch (SQLException e) {
            return Resultado.error("No se pudo consultar las salas.");
        }
    }

    public Resultado mostrarGeneros() {
        try {
            return Resultado.exito("Generos", generos.listarNombres());
        } catch (SQLException e) {
            return Resultado.error("No se pudo consultar los generos.");
        }
    }

    public Resultado funciones(int peliculaId, int cineId, LocalDate fecha) {
        if (peliculaId <= 0 || cineId <= 0 || fecha == null) {
            return Resultado.error("Selecciona pelicula, cine y fecha.");
        }
        try {
            List<Funcion> lista = funciones.buscar(peliculaId, cineId, fecha);
            return Resultado.exito(lista.isEmpty() ? "No hay funciones para esa fecha. Prueba con otro cine o dia." : "Horarios encontrados", lista);
        } catch (SQLException e) {
            return Resultado.error("No se pudieron consultar las funciones.");
        }
    }

    /** Todas las funciones de los proximos dias, sin filtros. */
    public Resultado todasLasFunciones(int dias) {
        try {
            List<Funcion> lista = funciones.listarProximas(dias);
            String texto = lista.isEmpty() ? "No hay funciones programadas."
                    : lista.size() + " funciones en los próximos " + dias + " días";
            return Resultado.exito(texto, lista);
        } catch (SQLException e) {
            return Resultado.error("No se pudieron consultar las funciones.");
        }
    }

    /** Funciones de una pelicula en los proximos dias, sin depender de un dia exacto. */
    public Resultado funcionesProximasDePelicula(int peliculaId, int dias) {
        try {
            List<Funcion> lista = funciones.listarProximasPorPelicula(peliculaId, dias);
            String texto = lista.isEmpty() ? "Esa película aún no tiene funciones programadas."
                    : lista.size() + " horarios disponibles en los próximos " + dias + " días";
            return Resultado.exito(texto, lista);
        } catch (SQLException e) {
            return Resultado.error("No se pudieron consultar las funciones.");
        }
    }

    public Resultado guardarPelicula(Pelicula pelicula) {
        if (!autenticacion.esAdministrador()) return Resultado.error("Solo el administrador puede gestionar peliculas.");
        if (pelicula.getTitulo() == null || pelicula.getTitulo().isBlank()) return Resultado.error("El titulo es obligatorio.");
        if (pelicula.getDuracion() <= 0) return Resultado.error("La duracion debe ser mayor a 0.");
        try {
            if (pelicula.getId() == 0) {
                if (pelicula.getIdApi() == null || pelicula.getIdApi() == 0) {
                    return Resultado.error("Para dar de alta una pelicula, importala primero desde la API.");
                }
                pelicula.setId(peliculas.insertar(pelicula));
            } else {
                peliculas.actualizar(pelicula);
            }
            return Resultado.exito("Pelicula guardada.", pelicula);
        } catch (SQLException e) {
            return Resultado.error("No se pudo guardar la pelicula. Revisa que el api_id sea unico.");
        }
    }

    public Resultado retirarPelicula(int id) {
        if (!autenticacion.esAdministrador()) return Resultado.error("Solo el administrador puede retirar peliculas.");
        try {
            peliculas.retirar(id);
            return Resultado.exito("Pelicula retirada de la cartelera.");
        } catch (SQLException e) {
            return Resultado.error("No se pudo retirar la pelicula.");
        }
    }

    public Resultado programarFuncion(Pelicula pelicula, Sala sala, LocalDateTime fechaHora,
                                      IdiomaFuncion idioma, FormatoFuncion formato, double precio) {
        if (!autenticacion.esAdministrador()) return Resultado.error("Solo el administrador puede programar funciones.");
        if (pelicula == null || sala == null || fechaHora == null || idioma == null || formato == null) {
            return Resultado.error("Completa todos los campos de la funcion.");
        }
        if (!pelicula.estaEnCartelera()) return Resultado.error("La pelicula no esta en cartelera.");
        if (fechaHora.isBefore(LocalDateTime.now())) return Resultado.error("La funcion debe ser futura.");
        if (precio <= 0) return Resultado.error("El precio debe ser mayor a 0.");
        try {
            if (funciones.hayTraslape(sala.getId(), fechaHora, pelicula.getDuracion())) {
                return Resultado.error("La sala ya tiene una funcion en ese horario (incluye 20 min de limpieza).");
            }
            Funcion funcion = new Funcion(0, pelicula, sala, fechaHora, idioma, formato,
                    BigDecimal.valueOf(precio));
            funcion.setId(funciones.insertar(funcion));
            return Resultado.exito("Funcion programada.", funcion);
        } catch (SQLException e) {
            return Resultado.error("No se pudo programar la funcion.");
        }
    }

    public CompletableFuture<Resultado> populares(int pagina) {
        return envolver(api.populares(pagina));
    }

    public CompletableFuture<Resultado> enCartelera(int pagina) {
        return envolver(api.enCartelera(pagina));
    }

    public CompletableFuture<Resultado> proximos(int pagina) {
        return envolver(api.proximosEstrenos(pagina));
    }

    public CompletableFuture<Resultado> buscar(String texto, int pagina) {
        if (texto == null || texto.isBlank()) {
            return CompletableFuture.completedFuture(Resultado.error("Escribe un titulo para buscar."));
        }
        return envolver(api.buscar(texto, pagina));
    }

    public CompletableFuture<Resultado> detalle(int id) {
        return envolver(api.detalle(id));
    }

    public CompletableFuture<Resultado> generos() {
        return envolver(api.generos());
    }

    public Resultado importarDeApi(PeliculaApi fuente) {
        if (!autenticacion.esAdministrador()) return Resultado.error("Solo el administrador puede importar peliculas.");
        if (fuente == null) return Resultado.error("No hay pelicula seleccionada.");
        try {
            if (peliculas.existeIdApi(fuente.getId())) {
                return Resultado.error("Esa pelicula ya esta en la base local (api_id unico).");
            }
            Pelicula pelicula = new Pelicula();
            pelicula.setIdApi(fuente.getId());
            pelicula.setTitulo(fuente.getTitulo());
            pelicula.setSinopsis(fuente.getSinopsis());
            pelicula.setDuracion(fuente.getDuracion() > 0 ? fuente.getDuracion() : 90);
            pelicula.setGenero(fuente.getGeneroPrincipal());
            pelicula.setDirector(fuente.getDirector());
            pelicula.setClasificacion(fuente.isAdulto() ? Clasificacion.D : Clasificacion.B);
            pelicula.setEstatus(EstatusPelicula.EN_CARTELERA);
            pelicula.setPosterPath(AlmacenPosters.guardar(fuente.getPosterPath(), fuente.getId()));
            pelicula.setId(peliculas.insertar(pelicula));
            return Resultado.exito("Pelicula importada a la cartelera local.", pelicula);
        } catch (SQLException e) {
            return Resultado.error("No se pudo importar la pelicula.");
        }
    }

    private CompletableFuture<Resultado> envolver(CompletableFuture<?> futuro) {
        return futuro.thenApply(dato -> Resultado.exito("Consulta a la API de Cinemex exitosa", dato))
                .exceptionally(error -> Resultado.error(mensaje(error)));
    }

    private String mensaje(Throwable error) {
        Throwable causa = error instanceof java.util.concurrent.CompletionException && error.getCause() != null
                ? error.getCause() : error;
        if (causa instanceof java.net.ConnectException || causa instanceof java.net.SocketTimeoutException) {
            return "No hay conexion con la API de Cinemex. Revisa tu internet.";
        }
        return causa.getMessage() == null ? "Error al consultar la API de Cinemex." : causa.getMessage();
    }

    public List<GeneroApi> generosDeApi() {
        try {
            return api.generos().join();
        } catch (Exception e) {
            return List.of();
        }
    }

    public String urlPoster(String posterPath) {
        return AlmacenPosters.urlPoster(posterPath);
    }
}
