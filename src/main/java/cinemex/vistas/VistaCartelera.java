package cinemex.vistas;

import cinemex.modelo.EstatusPelicula;
import cinemex.modelo.Pelicula;
import cinemex.util.AlmacenPosters;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/** Cartelera con hero destacado y tarjetas de poster, inspirada en cinemex.com. */
public class VistaCartelera {
    private final BorderPane root = new BorderPane();
    private final TextField busqueda = new TextField();
    private final Button btnBuscarApi = new Button("Buscar en la API");
    private final Button btnBuscarLocal = new Button("Buscar en mi base");
    private final Button btnPopulares = new Button("Populares");
    private final Button btnEnCartelera = new Button("Mi cartelera");
    private final Button btnProximos = new Button("Próximamente");
    private final Button btnAnterior = new Button("Anterior");
    private final Button btnSiguiente = new Button("Siguiente");
    private final ComboBox<String> comboGenero = new ComboBox<>();
    private final Label lblPagina = new Label();
    private final Button btnDetalle = new Button("Ver detalle");
    private final Button btnImportar = new Button("Importar de la API");
    private final Button btnHorarios = new Button("Comprar boletos");
    private final TableView<Pelicula> tabla = new TableView<>();
    private final ImageView poster = new ImageView();
    private final Label mensaje = new Label();

    private final Label heroBadge = new Label("DESTACADA DE LA SEMANA");
    private final Label heroTitulo = new Label("CINEMEX");
    private final Label heroDescripcion = new Label();
    private final Label seccion = Estilos.titulo("TODAS LAS PELÍCULAS");
    private final TilePane tarjetas = new TilePane();

    public VistaCartelera() {
        Estilos.primario(btnBuscarApi);
        Estilos.primario(btnHorarios);
        Estilos.primario(btnDetalle);
        Estilos.secundario(btnBuscarLocal);
        Estilos.secundario(btnEnCartelera);
        Estilos.secundario(btnPopulares);
        Estilos.secundario(btnProximos);
        Estilos.secundario(btnImportar);
        btnHorarios.getStyleClass().add("hero-boton");
        btnDetalle.getStyleClass().add("hero-boton");
        btnDetalle.getStyleClass().remove("primary");
        btnDetalle.getStyleClass().addAll("secondary", "hero-secundario");
        btnEnCartelera.setTooltip(new javafx.scene.control.Tooltip("Cartelera guardada en MySQL"));
        mensaje.getStyleClass().add("mensaje");

        busqueda.setPromptText("Busca una película...");
        busqueda.setPrefWidth(300);
        comboGenero.setPromptText("Todos los géneros");
        comboGenero.setPrefWidth(190);
        lblPagina.getStyleClass().add("paginacion");

        HBox fila1 = new HBox(8, Estilos.campo("Buscar:"), busqueda, btnBuscarApi, btnBuscarLocal);
        fila1.setAlignment(Pos.CENTER_LEFT);
        HBox fila2 = new HBox(8, btnEnCartelera, btnPopulares, btnProximos, btnAnterior,
                btnSiguiente, Estilos.campo("Género:"), comboGenero, lblPagina);
        fila2.setAlignment(Pos.CENTER_LEFT);
        VBox toolbar = new VBox(8, fila1, fila2);
        toolbar.getStyleClass().addAll("barra-herramientas", "barra-filtros");

        StackPane hero = construirHero();
        tarjetas.setHgap(14);
        tarjetas.setVgap(14);
        tarjetas.setPrefColumns(6);
        tarjetas.setPadding(new Insets(0, 6, 18, 6));

        VBox contenido = new VBox(18, hero, toolbar, seccion, tarjetas);
        contenido.setPadding(new Insets(18, 30, 24, 30));
        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-sin-borde");

        HBox acciones = new HBox(8, btnImportar, mensaje);
        acciones.getStyleClass().add("barra-acciones");
        acciones.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(mensaje, Priority.ALWAYS);

        root.setCenter(scroll);
        root.setBottom(acciones);

        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabla.getColumns().addAll(
                columna("Título", "titulo", 220),
                columna("Clasificación", "clasificacion", 110),
                columna("Género", "genero", 130),
                columna("Min", "duracion", 60),
                columna("Estatus", "estatus", 120),
                columna("ID API", "idApi", 90)
        );
        Label vacio = new Label("No hay películas para mostrar.");
        vacio.getStyleClass().add("texto-ayuda");
        tabla.setPlaceholder(vacio);
        tabla.itemsProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                nuevo.addListener((ListChangeListener<Pelicula>) cambio -> construirTarjetas());
            }
            construirTarjetas();
        });
    }

    private StackPane construirHero() {
        poster.setFitHeight(340);
        poster.setPreserveRatio(true);
        poster.setOpacity(0.85);
        StackPane.setAlignment(poster, Pos.CENTER_LEFT);
        StackPane.setMargin(poster, new Insets(0, 0, 0, 30));

        StackPane velo = new StackPane();
        velo.getStyleClass().add("hero-velo");

        heroBadge.getStyleClass().add("hero-badge");
        heroTitulo.getStyleClass().add("hero-titulo");
        heroDescripcion.getStyleClass().add("hero-descripcion");
        heroDescripcion.setText("Selecciona una película para ver el detalle y comprar boletos.");

        HBox botones = new HBox(10, btnHorarios, btnDetalle);
        botones.getStyleClass().add("hero-acciones");
        VBox informacion = new VBox(10, heroBadge, heroTitulo, heroDescripcion, botones);
        informacion.getStyleClass().add("hero-info");
        informacion.setMaxWidth(570);
        StackPane.setAlignment(informacion, Pos.CENTER_RIGHT);

        StackPane hero = new StackPane(poster, velo, informacion);
        hero.getStyleClass().add("hero-panel");
        return hero;
    }

    private void construirTarjetas() {
        tarjetas.getChildren().clear();
        for (Pelicula pelicula : tabla.getItems()) {
            VBox tarjeta = new VBox(6);
            tarjeta.getStyleClass().add("tarjeta-pelicula");
            tarjeta.setPrefWidth(178);

            StackPane cajaImagen = new StackPane();
            cajaImagen.getStyleClass().add("tarjeta-poster");
            cajaImagen.setPrefHeight(240);
            String url = AlmacenPosters.urlPoster(pelicula.getPosterPath());
            if (url == null) {
                Label sinPoster = new Label("Sin póster");
                sinPoster.getStyleClass().add("poster-sin-imagen");
                sinPoster.setMaxWidth(Double.MAX_VALUE);
                sinPoster.setMaxHeight(Double.MAX_VALUE);
                cajaImagen.getChildren().add(sinPoster);
            } else {
                ImageView imagen = new ImageView(new Image(url, true));
                imagen.setFitWidth(168);
                imagen.setFitHeight(232);
                imagen.setPreserveRatio(true);
                cajaImagen.getChildren().add(imagen);
            }

            Label badge = new Label(etiquetaEstatus(pelicula));
            badge.getStyleClass().addAll("badge", "ribbon");
            if (pelicula.getEstatus() == EstatusPelicula.PROXIMAMENTE) {
                badge.getStyleClass().add("fecha");
                badge.setText("PRÓXIMAMENTE");
            }
            StackPane.setAlignment(badge, Pos.TOP_LEFT);
            StackPane.setMargin(badge, new Insets(6));
            cajaImagen.getChildren().add(badge);

            Label nombre = new Label(pelicula.getTitulo() == null ? "Sin título" : pelicula.getTitulo());
            nombre.getStyleClass().add("tarjeta-titulo");
            nombre.setWrapText(true);
            nombre.setMaxWidth(168);
            Label meta = new Label((pelicula.getGenero() == null ? "General" : pelicula.getGenero())
                    + "  ·  " + pelicula.getDuracion() + " min");
            meta.getStyleClass().add("tarjeta-meta");
            VBox info = new VBox(2, nombre, meta);
            info.getStyleClass().add("tarjeta-info");

            tarjeta.getChildren().addAll(cajaImagen, info);
            tarjeta.setOnMouseClicked(e -> tabla.getSelectionModel().select(pelicula));
            tarjetas.getChildren().add(tarjeta);
        }
    }

    private String etiquetaEstatus(Pelicula pelicula) {
        EstatusPelicula estatus = pelicula.getEstatus();
        if (estatus == null) {
            return "CARTELERA";
        }
        return switch (estatus) {
            case EN_CARTELERA -> "ESTRENO";
            case PROXIMAMENTE -> "PREVENTA";
            case RETIRADA -> "RE-ESTRENO";
        };
    }

    public void setSeccion(String texto) {
        seccion.setText(texto);
    }

    /** Actualiza el texto del hero cuando cambia la película seleccionada. */
    public void setHero(Pelicula pelicula) {
        if (pelicula == null) {
            heroTitulo.setText("CINEMEX");
            heroBadge.setText("CARTELERA CINEMEX");
            heroDescripcion.setText("Selecciona una película para ver el detalle y comprar boletos.");
            return;
        }
        heroTitulo.setText(pelicula.getTitulo() == null ? "CINEMEX" : pelicula.getTitulo().toUpperCase());
        heroBadge.setText("DESTACADA DE LA SEMANA  ⭐");
        String sinopsis = pelicula.getSinopsis() == null ? "" : pelicula.getSinopsis().replaceAll("\\s+", " ").trim();
        if (sinopsis.length() > 190) {
            sinopsis = sinopsis.substring(0, 190) + "...";
        }
        String genero = pelicula.getGenero() == null ? "General" : pelicula.getGenero();
        heroDescripcion.setText(genero + "  •  " + pelicula.getDuracion() + " min\n" + sinopsis);
    }

    private TableColumn<Pelicula, ?> columna(String titulo, String propiedad, int ancho) {
        TableColumn<Pelicula, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        return col;
    }

    public BorderPane getRoot() { return root; }
    public TextField getBusqueda() { return busqueda; }
    public Button getBtnBuscarApi() { return btnBuscarApi; }
    public Button getBtnBuscarLocal() { return btnBuscarLocal; }
    public Button getBtnPopulares() { return btnPopulares; }
    public Button getBtnEnCartelera() { return btnEnCartelera; }
    public Button getBtnProximos() { return btnProximos; }
    public Button getBtnAnterior() { return btnAnterior; }
    public Button getBtnSiguiente() { return btnSiguiente; }
    public ComboBox<String> getComboGenero() { return comboGenero; }
    public Label getLblPagina() { return lblPagina; }
    public Button getBtnDetalle() { return btnDetalle; }
    public Button getBtnImportar() { return btnImportar; }
    public Button getBtnHorarios() { return btnHorarios; }
    public TableView<Pelicula> getTabla() { return tabla; }
    public ImageView getPoster() { return poster; }
    public Label getMensaje() { return mensaje; }
}
