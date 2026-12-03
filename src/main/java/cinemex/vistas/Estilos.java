package cinemex.vistas;

import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;

import java.util.Locale;

/** Utilidades pequenas para aplicar el mismo estilo a los controles de todas las vistas. */
public final class Estilos {
    private Estilos() { }

    public static void primario(Button boton) {
        boton.getStyleClass().add("primary");
    }

    public static void secundario(Button boton) {
        boton.getStyleClass().add("secondary");
    }

    public static Label titulo(String texto) {
        Label etiqueta = new Label(mayusculas(texto));
        etiqueta.getStyleClass().add("titulo-seccion");
        return etiqueta;
    }

    public static Label subtitulo(String texto) {
        Label etiqueta = new Label(mayusculas(texto));
        etiqueta.getStyleClass().add("subtitulo");
        return etiqueta;
    }

    private static String mayusculas(String texto) {
        return texto == null ? "" : texto.toUpperCase(Locale.ROOT);
    }

    public static Label campo(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("etiqueta-campo");
        return etiqueta;
    }

    public static Label mensaje() {
        Label etiqueta = new Label();
        etiqueta.getStyleClass().add("mensaje");
        return etiqueta;
    }

    /** Aplica la hoja de estilos de la app a un dialogo o alerta. */
    public static void dialogo(DialogPane panel) {
        if (panel == null) {
            return;
        }
        var hoja = Estilos.class.getResource("/cinemex.css");
        if (hoja != null) {
            panel.getStylesheets().add(hoja.toExternalForm());
        }
    }
}
