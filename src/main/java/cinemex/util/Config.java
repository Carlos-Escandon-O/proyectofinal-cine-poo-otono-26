package cinemex.util;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Properties PROPIEDADES = cargar();

    private Config() {
    }

    private static Properties cargar() {
        Properties props = new Properties();
        try {
            Path archivo = Path.of("config.properties");
            if (Files.exists(archivo)) {
                try (var lector = Files.newBufferedReader(archivo)) {
                    props.load(lector);
                }
            } else {
                InputStream recurso = Config.class.getClassLoader().getResourceAsStream("config.properties");
                if (recurso != null) {
                    props.load(recurso);
                    recurso.close();
                }
            }
        } catch (Exception e) {
            System.err.println("No se pudo leer config.properties: " + e.getMessage());
        }
        return props;
    }

    public static String get(String clave, String valorPorDefecto) {
        String valor = PROPIEDADES.getProperty(clave);
        return valor == null || valor.isBlank() ? valorPorDefecto : valor.trim();
    }

    public static String get(String clave) {
        return get(clave, "");
    }
}
