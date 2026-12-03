package cinemex.controladores;

import cinemex.api.PeliculaApi;
import cinemex.modelo.Pelicula;
import cinemex.servicios.Resultado;
import cinemex.servicios.ServicioCatalogo;
import cinemex.vistas.Estilos;
import cinemex.util.AlmacenPosters;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Ficha de una pelicula, tanto del catalogo de la API como de la cartelera local. */
public final class ControladorDetalle {
    private ControladorDetalle() {
    }

    private record Detalle(String titulo, String sinopsis, String genero, int duracion,
                           String fechaEstreno, String director, String clasificacion,
                           String posterPath, boolean adulto) {
    }

    public static void mostrar(Stage propietario, PeliculaApi pelicula,
                               ServicioCatalogo catalogo, ControladorPrincipal principal) {
        Detalle detalle = new Detalle(
                pelicula.getTitulo(), pelicula.getSinopsis(), pelicula.getGeneroPrincipal(),
                pelicula.getDuracion(), pelicula.getFechaEstreno(), pelicula.getDirector(),
                pelicula.getClasificacion(), pelicula.getPosterPath(), pelicula.isAdulto());
        abrir(propietario, pelicula, detalle, catalogo, principal);
    }

    public static void mostrarLocal(Stage propietario, Pelicula pelicula,
                                    ServicioCatalogo catalogo, ControladorPrincipal principal) {
        Detalle detalle = new Detalle(
                pelicula.getTitulo(), pelicula.getSinopsis(), pelicula.getGenero(),
                pelicula.getDuracion(), null, pelicula.getDirector(),
                pelicula.getClasificacion() == null ? null : pelicula.getClasificacion().name(),
                pelicula.getPosterPath(), false);
        abrir(propietario, null, detalle, catalogo, principal);
    }

    private static void abrir(Stage propietario, PeliculaApi fuente, Detalle detalle,
                              ServicioCatalogo catalogo, ControladorPrincipal principal) {
        String tituloTexto = nulo(detalle.titulo(), "Sin título");
        String genero = nulo(detalle.genero(), "General");
        String duracion = detalle.duracion() > 0 ? detalle.duracion() + " min" : "N/D";
        String estreno = nulo(detalle.fechaEstreno(), "N/D");
        String director = nulo(detalle.director(), "N/D");
        String clasificacion = nulo(detalle.clasificacion(),
                detalle.adulto() ? "Adultos" : "General");

        Stage ventana = new Stage();
        ventana.initOwner(propietario);
        ventana.setTitle(tituloTexto);

        StackPane cajaPoster = new StackPane();
        cajaPoster.getStyleClass().add("detalle-poster-caja");
        ImageView poster = new ImageView();
        poster.setFitWidth(140);
        poster.setPreserveRatio(true);
        String url = AlmacenPosters.urlPoster(detalle.posterPath());
        if (url == null) {
            Label sinPoster = new Label("SIN PÓSTER");
            sinPoster.getStyleClass().add("poster-sin-imagen");
            sinPoster.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            sinPoster.setAlignment(Pos.CENTER);
            cajaPoster.getChildren().add(sinPoster);
        } else {
            try {
                poster.setImage(new Image(url, true));
                cajaPoster.getChildren().add(poster);
            } catch (Exception e) {
                Label sinPoster = new Label("SIN PÓSTER");
                sinPoster.getStyleClass().add("poster-sin-imagen");
                cajaPoster.getChildren().add(sinPoster);
            }
        }

        Label titulo = new Label(tituloTexto);
        titulo.getStyleClass().add("detalle-titulo");
        titulo.setWrapText(true);
        Label clasificacionBadge = new Label(clasificacion);
        clasificacionBadge.getStyleClass().add("detalle-clasificacion");
        Label meta = new Label(genero + "   •   " + duracion + "   •   Estreno " + estreno);
        meta.getStyleClass().add("detalle-meta");
        meta.setWrapText(true);

        VBox texto = new VBox(10, titulo, clasificacionBadge, meta);
        texto.getStyleClass().add("detalle-texto");
        texto.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texto, Priority.ALWAYS);
        HBox cabecera = new HBox(22, cajaPoster, texto);
        cabecera.getStyleClass().add("detalle-cabecera");
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Label sinopsisTitulo = new Label("SINOPSIS");
        sinopsisTitulo.getStyleClass().add("detalle-seccion");
        Label sinopsis = new Label(nulo(detalle.sinopsis(), "Sin sinopsis disponible."));
        sinopsis.getStyleClass().add("detalle-sinopsis");
        sinopsis.setWrapText(true);

        Label fichaTitulo = new Label("FICHA TÉCNICA");
        fichaTitulo.getStyleClass().add("detalle-seccion");
        GridPane ficha = new GridPane();
        ficha.setHgap(34);
        ficha.setVgap(12);
        ficha.add(campo("GÉNERO", genero), 0, 0);
        ficha.add(campo("DURACIÓN", duracion), 1, 0);
        ficha.add(campo("ESTRENO", estreno), 0, 1);
        ficha.add(campo("DIRECTOR", director), 1, 1);
        ficha.add(campo("CLASIFICACIÓN", clasificacion), 0, 2);
        ficha.add(campo("CARTEL", fuente == null ? "MI CARTELERA" : "CATÁLOGO"), 1, 2);

        VBox bloqueSinopsis = new VBox(8, sinopsisTitulo, sinopsis);
        bloqueSinopsis.getStyleClass().add("detalle-bloque");
        VBox bloqueFicha = new VBox(10, fichaTitulo, ficha);
        bloqueFicha.getStyleClass().add("detalle-bloque");
        VBox cuerpo = new VBox(16, bloqueSinopsis, bloqueFicha);
        cuerpo.getStyleClass().add("detalle-cuerpo");
        cuerpo.setPadding(new Insets(22, 30, 24, 30));
        ScrollPane scroll = new ScrollPane(cuerpo);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-sin-borde");

        Button importar = new Button("Importar a mi cartelera");
        Estilos.primario(importar);
        importar.setDisable(fuente == null || !catalogo.esAdministrador());
        if (fuente == null) {
            importar.setTooltip(new Tooltip("Esta película ya está en tu cartelera."));
        }
        importar.setOnAction(e -> {
            Resultado resultado = catalogo.importarDeApi(fuente);
            Alert alerta = new Alert(resultado.isOk() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                    resultado.getMensaje(), ButtonType.OK);
            Estilos.dialogo(alerta.getDialogPane());
            alerta.showAndWait();
            if (resultado.isOk()) {
                principal.mensaje(resultado.getMensaje());
                ventana.close();
            }
        });
        Button cerrar = new Button("Cerrar");
        Estilos.secundario(cerrar);
        cerrar.setOnAction(e -> ventana.close());
        HBox acciones = new HBox(10, importar, cerrar);
        acciones.getStyleClass().add("detalle-acciones");
        acciones.setAlignment(Pos.CENTER_RIGHT);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("detalle-root");
        root.setTop(cabecera);
        root.setCenter(scroll);
        root.setBottom(acciones);

        Scene escena = new Scene(root, 900, 600);
        escena.getStylesheets().add(
                ControladorDetalle.class.getResource("/cinemex.css").toExternalForm());
        ventana.setScene(escena);
        ventana.setMinWidth(720);
        ventana.setMinHeight(520);
        ventana.centerOnScreen();
        ventana.show();
    }

    private static VBox campo(String etiqueta, String valor) {
        Label titulo = new Label(etiqueta);
        titulo.getStyleClass().add("detalle-etiqueta");
        Label texto = new Label(valor);
        texto.getStyleClass().add("detalle-valor");
        texto.setWrapText(true);
        return new VBox(3, titulo, texto);
    }

    private static String nulo(String valor, String porDefecto) {
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }
}
