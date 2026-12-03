package cinemex.vistas;

import cinemex.modelo.Funcion;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/** Horarios de funciones con el mismo lenguaje visual que la cartelera. */
public class VistaFunciones {
    private final BorderPane root = new BorderPane();
    private final ComboBox<cinemex.modelo.Pelicula> comboPelicula = new ComboBox<>();
    private final ComboBox<cinemex.modelo.Cine> comboCine = new ComboBox<>();
    private final DatePicker fecha = new DatePicker(LocalDate.now());
    private final Button btnBuscar = new Button("Buscar horarios");
    private final Button btnTodas = new Button("Ver todas las funciones");
    private final Button btnElegir = new Button("Elegir asientos");
    private final TableView<Funcion> tabla = new TableView<>();
    private final Label mensaje = new Label();

    public VistaFunciones() {
        Estilos.primario(btnBuscar);
        Estilos.primario(btnTodas);
        Estilos.primario(btnElegir);
        mensaje.getStyleClass().add("mensaje");

        FlowPane filtros = new FlowPane(8, 8, Estilos.campo("Película:"), comboPelicula,
                Estilos.campo("Cine:"), comboCine, Estilos.campo("Fecha:"), fecha, btnBuscar, btnTodas);
        filtros.getStyleClass().add("barra-filtros");
        filtros.setAlignment(Pos.CENTER_LEFT);
        comboPelicula.setPrefWidth(260);
        comboCine.setPrefWidth(220);

        VBox superior = new VBox(12, Estilos.titulo("HORARIOS"), filtros);
        superior.setPadding(new Insets(22, 26, 12, 26));

        TableColumn<Funcion, String> colCine = new TableColumn<>("Cine");
        colCine.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue() != null && c.getValue().getCineNombre() != null
                        ? c.getValue().getCineNombre() : ""));
        colCine.setPrefWidth(150);

        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabla.getColumns().addAll(
                columna("Fecha y hora", "fechaHora", 150),
                columna("Película", "pelicula", 200),
                colCine,
                columna("Sala", "sala", 140),
                columna("Idioma", "idioma", 100),
                columna("Formato", "formato", 90),
                columna("Precio base", "precioBase", 100)
        );
        Label vacio = new Label("No hay funciones para los filtros seleccionados.");
        vacio.getStyleClass().add("texto-ayuda");
        tabla.setPlaceholder(vacio);
        HBox acciones = new HBox(8, btnElegir, mensaje);
        acciones.getStyleClass().add("barra-acciones");
        acciones.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(mensaje, Priority.ALWAYS);

        VBox centro = new VBox(tabla);
        centro.getStyleClass().add("contenedor-tabla");
        VBox.setVgrow(tabla, Priority.ALWAYS);
        root.setTop(superior);
        root.setCenter(centro);
        root.setBottom(acciones);
    }

    private TableColumn<Funcion, ?> columna(String titulo, String propiedad, int ancho) {
        TableColumn<Funcion, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        return col;
    }

    public BorderPane getRoot() { return root; }
    public ComboBox<cinemex.modelo.Pelicula> getComboPelicula() { return comboPelicula; }
    public ComboBox<cinemex.modelo.Cine> getComboCine() { return comboCine; }
    public DatePicker getFecha() { return fecha; }
    public Button getBtnBuscar() { return btnBuscar; }
    public Button getBtnTodas() { return btnTodas; }
    public Button getBtnElegir() { return btnElegir; }
    public TableView<Funcion> getTabla() { return tabla; }
    public Label getMensaje() { return mensaje; }
}
