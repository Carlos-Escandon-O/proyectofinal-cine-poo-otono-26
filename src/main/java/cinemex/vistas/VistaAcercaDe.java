package cinemex.vistas;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Vista estatica de informacion del proyecto. */
public class VistaAcercaDe {
    private final StackPane root = new StackPane();
    private final VBox panel = new VBox(16);

    public VistaAcercaDe() {
        panel.getStyleClass().addAll("panel", "acerca-panel");
        panel.setMaxWidth(780);
        panel.setMaxHeight(Region.USE_PREF_SIZE);

        Label titulo = Estilos.titulo("CINEMEX - ENTREGABLE 2");
        Label detalle = new Label("Las peliculas se obtienen de la API de Cinemex. "
                + "La base de datos local guarda la cartelera del cine, "
                + "las funciones y las compras.");
        detalle.getStyleClass().add("texto-ayuda");
        detalle.setWrapText(true);

        panel.getChildren().addAll(titulo, detalle);
        panel.setAlignment(Pos.CENTER_LEFT);

        root.getStyleClass().add("acerca-root");
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.getChildren().add(panel);
    }

    public StackPane getRoot() {
        return root;
    }
}
