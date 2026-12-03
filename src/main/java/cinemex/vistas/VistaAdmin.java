package cinemex.vistas;

import cinemex.modelo.Pelicula;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class VistaAdmin {
    private final BorderPane root = new BorderPane();
    private final Label mensaje = new Label();
    private final TableView<Pelicula> tabla = new TableView<>();
    private final TextField titulo = new TextField();
    private final TextArea sinopsis = new TextArea();
    private final TextField duracion = new TextField("90");
    private final TextField genero = new TextField();
    private final TextField director = new TextField();
    private final ComboBox<cinemex.modelo.Clasificacion> clasificacion = new ComboBox<>();
    private final ComboBox<cinemex.modelo.EstatusPelicula> estatus = new ComboBox<>();
    private final TextField posterPath = new TextField();
    private final Button btnGuardar = new Button("Guardar pelicula");
    private final Button btnRetirar = new Button("Retirar pelicula");
    private final TextField idApi = new TextField();
    private final Button btnImportar = new Button("Importar de la API");

    private final ComboBox<Pelicula> comboPelicula = new ComboBox<>();
    private final ComboBox<cinemex.modelo.Cine> comboCine = new ComboBox<>();
    private final ComboBox<cinemex.modelo.Sala> comboSala = new ComboBox<>();
    private final TextField fechaHora = new TextField();
    private final ComboBox<cinemex.modelo.IdiomaFuncion> idioma = new ComboBox<>();
    private final ComboBox<cinemex.modelo.FormatoFuncion> formato = new ComboBox<>();
    private final TextField precio = new TextField("95.00");
    private final Button btnProgramar = new Button("Programar funcion");

    public VistaAdmin() {
        Estilos.primario(btnGuardar);
        Estilos.primario(btnImportar);
        Estilos.primario(btnProgramar);
        Estilos.secundario(btnRetirar);
        mensaje.getStyleClass().add("mensaje");

        clasificacion.getItems().addAll(cinemex.modelo.Clasificacion.values());
        clasificacion.getSelectionModel().select(cinemex.modelo.Clasificacion.B);
        estatus.getItems().addAll(cinemex.modelo.EstatusPelicula.values());
        estatus.getSelectionModel().select(cinemex.modelo.EstatusPelicula.EN_CARTELERA);
        idioma.getItems().addAll(cinemex.modelo.IdiomaFuncion.values());
        idioma.getSelectionModel().select(cinemex.modelo.IdiomaFuncion.SUBTITULADA);
        formato.getItems().addAll(cinemex.modelo.FormatoFuncion.values());
        formato.getSelectionModel().select(cinemex.modelo.FormatoFuncion.DOS_D);
        fechaHora.setPromptText("yyyy-MM-dd HH:mm");

        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabla.getColumns().addAll(
                col("Id", "id", 60),
                col("Titulo", "titulo", 220),
                col("Clasificacion", "clasificacion", 110),
                col("Estatus", "estatus", 130),
                col("ID API", "idApi", 80)
        );
        Label vacio = new Label("No hay peliculas en la base local.");
        vacio.getStyleClass().add("texto-ayuda");
        tabla.setPlaceholder(vacio);

        GridPane datos = new GridPane(8, 8);
        datos.add(new Label("Titulo"), 0, 0);
        datos.add(titulo, 1, 0);
        datos.add(new Label("Sinopsis"), 0, 1);
        datos.add(sinopsis, 1, 1);
        datos.add(new Label("Duracion (min)"), 0, 2);
        datos.add(duracion, 1, 2);
        datos.add(new Label("Genero"), 0, 3);
        datos.add(genero, 1, 3);
        datos.add(new Label("Director"), 0, 4);
        datos.add(director, 1, 4);
        datos.add(new Label("Clasificacion"), 0, 5);
        datos.add(clasificacion, 1, 5);
        datos.add(new Label("Estatus"), 0, 6);
        datos.add(estatus, 1, 6);
        datos.add(new Label("Poster path"), 0, 7);
        datos.add(posterPath, 1, 7);
        sinopsis.setPrefRowCount(3);
        datos.getStyleClass().add("form-grid");
        tabla.setPrefHeight(240);

        HBox accionesPelicula = new HBox(8, btnGuardar, btnRetirar,
                new Label("Importar id de la API:"), idApi, btnImportar);
        accionesPelicula.getStyleClass().add("acciones-formulario");
        accionesPelicula.setAlignment(Pos.CENTER_LEFT);
        VBox superior = new VBox(12, Estilos.titulo("ADMINISTRACIÓN"),
                Estilos.subtitulo("Catálogo local"), tabla,
                new Separator(), Estilos.subtitulo("Alta / edición de película"), datos, accionesPelicula);
        superior.getStyleClass().add("admin-seccion");

        GridPane funcion = new GridPane(8, 8);
        funcion.add(new Label("Pelicula"), 0, 0);
        funcion.add(comboPelicula, 1, 0);
        funcion.add(new Label("Cine"), 0, 1);
        funcion.add(comboCine, 1, 1);
        funcion.add(new Label("Sala"), 0, 2);
        funcion.add(comboSala, 1, 2);
        funcion.add(new Label("Fecha y hora"), 0, 3);
        funcion.add(fechaHora, 1, 3);
        funcion.add(new Label("Idioma"), 0, 4);
        funcion.add(idioma, 1, 4);
        funcion.add(new Label("Formato"), 0, 5);
        funcion.add(formato, 1, 5);
        funcion.add(new Label("Precio base"), 0, 6);
        funcion.add(precio, 1, 6);
        funcion.add(btnProgramar, 1, 7);
        funcion.getStyleClass().add("form-grid");

        VBox inferior = new VBox(10, new Separator(), Estilos.subtitulo("Programar función"), funcion, mensaje);
        inferior.getStyleClass().add("admin-seccion");
        VBox contenido = new VBox(16, superior, inferior);
        contenido.setPadding(new Insets(20, 24, 24, 24));
        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-sin-borde");
        root.setCenter(scroll);
    }

    private TableColumn<Pelicula, ?> col(String titulo, String propiedad, int ancho) {
        TableColumn<Pelicula, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        return col;
    }

    public BorderPane getRoot() { return root; }
    public Label getMensaje() { return mensaje; }
    public TableView<Pelicula> getTabla() { return tabla; }
    public TextField getTitulo() { return titulo; }
    public TextArea getSinopsis() { return sinopsis; }
    public TextField getDuracion() { return duracion; }
    public TextField getGenero() { return genero; }
    public TextField getDirector() { return director; }
    public ComboBox<cinemex.modelo.Clasificacion> getClasificacion() { return clasificacion; }
    public ComboBox<cinemex.modelo.EstatusPelicula> getEstatus() { return estatus; }
    public TextField getPosterPath() { return posterPath; }
    public Button getBtnGuardar() { return btnGuardar; }
    public Button getBtnRetirar() { return btnRetirar; }
    public TextField getIdApi() { return idApi; }
    public Button getBtnImportar() { return btnImportar; }
    public ComboBox<Pelicula> getComboPelicula() { return comboPelicula; }
    public ComboBox<cinemex.modelo.Cine> getComboCine() { return comboCine; }
    public ComboBox<cinemex.modelo.Sala> getComboSala() { return comboSala; }
    public TextField getFechaHora() { return fechaHora; }
    public ComboBox<cinemex.modelo.IdiomaFuncion> getIdioma() { return idioma; }
    public ComboBox<cinemex.modelo.FormatoFuncion> getFormato() { return formato; }
    public TextField getPrecio() { return precio; }
    public Button getBtnProgramar() { return btnProgramar; }
}
