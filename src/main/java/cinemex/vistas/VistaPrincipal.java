package cinemex.vistas;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Estructura principal: cabecera blanca, navegacion, estado y footer oscuro tipo Cinemex. */
public class VistaPrincipal {
    private final BorderPane root = new BorderPane();
    private final TabPane pestanas = new TabPane();
    private final Label estado = new Label("Listo.");
    private final Label usuario = new Label("Invitado");

    public VistaPrincipal() {
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Label nombreLogo = new Label("Cinemex");
        nombreLogo.getStyleClass().add("logo-cinemex");

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        usuario.getStyleClass().add("usuario-cabecera");

        HBox cabecera = new HBox(12, nombreLogo, espacio, usuario);
        cabecera.getStyleClass().add("cabecera");
        cabecera.setAlignment(Pos.CENTER_LEFT);

        VBox contenedor = new VBox(pestanas, estado);
        VBox.setVgrow(pestanas, Priority.ALWAYS);
        estado.getStyleClass().add("barra-estado");

        VBox pie = construirPie();

        root.setTop(cabecera);
        root.setCenter(contenedor);
        root.setBottom(pie);
    }

    private VBox construirPie() {
        Label derechos = new Label("Derechos reservados © Cadena Méxicana de exhibición S.A de CV 2013.");
        Label detalle = new Label("Proyecto final POO  ·  Cartelera, horarios, asientos y compra de boletos");
        derechos.getStyleClass().add("pie-texto");
        detalle.getStyleClass().add("pie-texto");
        VBox pie = new VBox(3, derechos, detalle);
        pie.getStyleClass().add("pie");
        return pie;
    }

    public BorderPane getRoot() { return root; }
    public TabPane getPestanas() { return pestanas; }
    public Label getEstado() { return estado; }
    public Label getUsuario() { return usuario; }
}
