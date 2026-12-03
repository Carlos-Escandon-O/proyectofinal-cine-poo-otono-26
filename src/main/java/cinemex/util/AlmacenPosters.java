package cinemex.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** Guarda los carteles en ~/.cinemex/posters y resuelve la ruta guardada en la BD. */
public final class AlmacenPosters {
    private static final String PREFIJO = "posters/";
    private static final Path DIRECTORIO = Path.of(
            System.getProperty("user.home"), ".cinemex", "posters");

    private AlmacenPosters() { }

    /** Devuelve la ruta relativa del cartel, o null si no se pudo descargar. */
    public static String guardar(String url, int idApi) {
        if (url == null || url.isBlank()) {
            return null;
        }
        String relativa = PREFIJO + idApi + ".jpg";
        try {
            Files.createDirectories(DIRECTORIO);
            Path archivo = DIRECTORIO.resolve(idApi + ".jpg");
            if (Files.exists(archivo) && Files.size(archivo) > 0) {
                return relativa;
            }
            HttpRequest solicitud = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(20)).GET().build();
            HttpResponse<byte[]> respuesta = HttpClient.newHttpClient()
                    .send(solicitud, HttpResponse.BodyHandlers.ofByteArray());
            if (respuesta.statusCode() != 200) {
                return null;
            }
            Files.write(archivo, respuesta.body());
            return relativa;
        } catch (Exception e) {
            return null;
        }
    }

    /** Convierte una ruta guardada en la BD en una URL que JavaFX pueda abrir. */
    public static String urlPoster(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        if (ruta.startsWith(PREFIJO)) {
            Path archivo = DIRECTORIO.resolve(ruta.substring(PREFIJO.length()));
            return Files.exists(archivo) ? archivo.toUri().toString() : null;
        }
        return ruta.startsWith("http://") || ruta.startsWith("https://") ? ruta : null;
    }
}
