package cinemex.api;

import cinemex.util.Config;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Cliente HTTP de la API de Cinemex, que expone las peliculas de la API.
 * Devuelve objetos de modelo; el JSON nunca llega a las vistas.
 */
public class CinemexApiClient {
    private static final String BASE_POR_DEFECTO =
            "https://cinemex-api-bye8gdg4chbsa7e3.northcentralus-01.azurewebsites.net/api/peliculas";
    private static final int TAMANO_PAGINA = 20;
    private static final int MAX_PAGINAS_BUSQUEDA = 5;
    private static final int MAX_PAGINAS = 100;

    private final String base = quitarBarraFinal(Config.get("cinemex.api.base", BASE_POR_DEFECTO));
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    public CinemexApiClient() {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public CompletableFuture<RespuestaApi<PeliculaApi>> populares(int pagina) {
        return pagina("/populares", pagina);
    }

    public CompletableFuture<RespuestaApi<PeliculaApi>> enCartelera(int pagina) {
        return pagina("/cartelera", pagina);
    }

    public CompletableFuture<RespuestaApi<PeliculaApi>> proximosEstrenos(int pagina) {
        return pagina("/proximos-estrenos", pagina);
    }

    public CompletableFuture<PeliculaApi> detalle(int id) {
        return getJson("/" + id, Map.of(), new TypeReference<PeliculaApi>() {});
    }

    /**
     * Catalogo a importar: todas las paginas de cartelera y proximos estrenos,
     * sin repetir peliculas por id. El listado de populares tiene 20 001 titulos
     * y queda fuera de la importacion automatica.
     */
    public CompletableFuture<List<PeliculaApi>> todo() {
        CompletableFuture<List<PeliculaApi>> cartelera = todas("/cartelera", MAX_PAGINAS);
        CompletableFuture<List<PeliculaApi>> proximos = todas("/proximos-estrenos", MAX_PAGINAS);
        return CompletableFuture.allOf(cartelera, proximos).thenApply(ignorado -> {
            Map<Integer, PeliculaApi> unicas = new LinkedHashMap<>();
            for (CompletableFuture<List<PeliculaApi>> futuro : List.of(cartelera, proximos)) {
                for (PeliculaApi pelicula : futuro.join()) {
                    if (pelicula == null || pelicula.getId() <= 0
                            || pelicula.getTitulo() == null || pelicula.getTitulo().isBlank()) {
                        continue;
                    }
                    unicas.putIfAbsent(pelicula.getId(), pelicula);
                }
            }
            return new ArrayList<>(unicas.values());
        });
    }

    /** La API no expone busqueda: se filtran las paginas disponibles en el cliente. */
    public CompletableFuture<RespuestaApi<PeliculaApi>> buscar(String texto, int pagina) {
        String needle = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        CompletableFuture<List<PeliculaApi>> cartelera = todas("/cartelera", MAX_PAGINAS_BUSQUEDA);
        CompletableFuture<List<PeliculaApi>> proximos = todas("/proximos-estrenos", 2);
        return cartelera.thenCombine(proximos, (enCines, porEstrenar) -> {
            Map<Integer, PeliculaApi> encontradas = new LinkedHashMap<>();
            for (PeliculaApi pelicula : enCines) {
                if (coincide(pelicula, needle)) {
                    encontradas.putIfAbsent(pelicula.getId(), pelicula);
                }
            }
            for (PeliculaApi pelicula : porEstrenar) {
                if (coincide(pelicula, needle)) {
                    encontradas.putIfAbsent(pelicula.getId(), pelicula);
                }
            }
            return new ArrayList<>(encontradas.values());
        }).thenApply(lista -> paginar(lista, pagina));
    }

    /**
     * La API no expone catalogo de generos y los listados no los incluyen:
     * se consulta el detalle de una muestra de peliculas.
     */
    public CompletableFuture<List<GeneroApi>> generos() {
        return pagina("/cartelera", 1).thenCompose(respuesta -> {
            List<PeliculaApi> muestra = seguras(respuesta.getResultados());
            int cantidad = Math.min(8, muestra.size());
            List<CompletableFuture<PeliculaApi>> detalles = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                detalles.add(detalle(muestra.get(i).getId()).exceptionally(error -> null));
            }
            CompletableFuture<Void> espera = CompletableFuture.allOf(
                    detalles.toArray(CompletableFuture[]::new));
            return espera.thenApply(ignorado -> {
                Map<String, GeneroApi> unicos = new LinkedHashMap<>();
                for (CompletableFuture<PeliculaApi> futuro : detalles) {
                    PeliculaApi pelicula = futuro.join();
                    if (pelicula == null || pelicula.getGeneros() == null) {
                        continue;
                    }
                    for (GeneroApi genero : pelicula.getGeneros()) {
                        String nombre = genero == null ? null : genero.getNombre();
                        if (nombre != null && !nombre.isBlank()) {
                            unicos.putIfAbsent(nombre, new GeneroApi(unicos.size() + 1, nombre));
                        }
                    }
                }
                return new ArrayList<>(unicos.values());
            });
        });
    }

    private CompletableFuture<RespuestaApi<PeliculaApi>> pagina(String ruta, int pagina) {
        return getJson(ruta, parametros(pagina), new TypeReference<RespuestaApi<PeliculaApi>>() {});
    }

    /** Recupera varias paginas de un listado para buscar o derivar generos. */
    private CompletableFuture<List<PeliculaApi>> todas(String ruta, int maxPaginas) {
        return getJson(ruta, parametros(1), new TypeReference<RespuestaApi<PeliculaApi>>() {})
                .thenCompose(primera -> {
                    int total = Math.min(Math.max(1, primera.getPaginasTotales()), maxPaginas);
                    List<CompletableFuture<RespuestaApi<PeliculaApi>>> siguientes = new ArrayList<>();
                    for (int p = 2; p <= total; p++) {
                        siguientes.add(getJson(ruta, parametros(p),
                                new TypeReference<RespuestaApi<PeliculaApi>>() {}));
                    }
                    CompletableFuture<Void> espera = CompletableFuture.allOf(
                            siguientes.toArray(CompletableFuture[]::new));
                    return espera.thenApply(ignorado -> {
                        List<PeliculaApi> lista = new ArrayList<>(seguras(primera.getResultados()));
                        for (CompletableFuture<RespuestaApi<PeliculaApi>> futuro : siguientes) {
                            lista.addAll(seguras(futuro.join().getResultados()));
                        }
                        return lista;
                    });
                });
    }

    private RespuestaApi<PeliculaApi> paginar(List<PeliculaApi> lista, int pagina) {
        int totalPaginas = Math.max(1, (int) Math.ceil(lista.size() / (double) TAMANO_PAGINA));
        int actual = Math.min(Math.max(1, pagina), totalPaginas);
        int desde = Math.min((actual - 1) * TAMANO_PAGINA, lista.size());
        int hasta = Math.min(desde + TAMANO_PAGINA, lista.size());
        return new RespuestaApi<>(actual, new ArrayList<>(lista.subList(desde, hasta)), totalPaginas);
    }

    private boolean coincide(PeliculaApi pelicula, String needle) {
        return needle.isEmpty() || (pelicula.getTitulo() != null
                && pelicula.getTitulo().toLowerCase(Locale.ROOT).contains(needle));
    }

    private Map<String, String> parametros(int pagina) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("page", String.valueOf(Math.max(1, pagina)));
        return params;
    }

    private List<PeliculaApi> seguras(List<PeliculaApi> resultados) {
        return resultados == null ? List.of() : resultados;
    }

    private <T> CompletableFuture<T> getJson(String ruta, Map<String, String> params,
                                             TypeReference<T> tipo) {
        return get(ruta, params).thenApply(json -> {
            try {
                return mapper.readValue(json, tipo);
            } catch (Exception e) {
                throw new CompletionException(new IllegalStateException(
                        "No se pudo interpretar la respuesta de la API de Cinemex.", e));
            }
        });
    }

    private CompletableFuture<String> get(String ruta, Map<String, String> params) {
        StringBuilder url = new StringBuilder(base).append(ruta);
        if (!params.isEmpty()) {
            url.append('?');
            int i = 0;
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (i++ > 0) {
                    url.append('&');
                }
                url.append(codificar(entry.getKey())).append('=').append(codificar(entry.getValue()));
            }
        }
        HttpRequest solicitud = HttpRequest.newBuilder(URI.create(url.toString()))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        return http.sendAsync(solicitud, HttpResponse.BodyHandlers.ofString())
                .thenApply(respuesta -> {
                    if (respuesta.statusCode() == 200) {
                        return respuesta.body();
                    }
                    throw new CompletionException(new IllegalStateException(
                            mensajeError(respuesta.statusCode(), respuesta.body())));
                });
    }

    private String mensajeError(int status, String cuerpo) {
        String detalle = "";
        try {
            var nodo = mapper.readTree(cuerpo);
            if (nodo.hasNonNull("error")) {
                detalle = nodo.get("error").asText();
            }
        } catch (Exception ignorado) {
            // La API no siempre devuelve JSON en sus respuestas de error.
        }
        if (!detalle.isBlank()) {
            return detalle;
        }
        return switch (status) {
            case 404 -> "No se encontro la pelicula en la API de Cinemex.";
            case 500 -> "La API de Cinemex no pudo consultar el catalogo.";
            default -> "La API de Cinemex respondio con el codigo " + status + ".";
        };
    }

    private String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }

    private static String quitarBarraFinal(String valor) {
        return valor.endsWith("/") ? valor.substring(0, valor.length() - 1) : valor;
    }
}
