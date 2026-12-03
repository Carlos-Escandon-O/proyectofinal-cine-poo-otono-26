package cinemex.vistas;

import cinemex.modelo.Boleto;
import cinemex.modelo.TipoBoleto;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Seleccion de asientos y resumen de compra. */
public class VistaAsientos {
    private final BorderPane root = new BorderPane();
    private final Label lblFuncion = new Label("Selecciona una función en la pestaña Horarios.");
    private final Label lblSala = new Label();
    private final GridPane grid = new GridPane();
    private final TableView<Boleto> tabla = new TableView<>();
    private final ComboBox<TipoBoleto> comboTipo = new ComboBox<>();
    private final Button btnAplicarTipo = new Button("Aplicar tipo");
    private final Button btnQuitar = new Button("Quitar asiento");
    private final Label lblTotal = new Label("Total: $0.00");
    private final Button btnPagar = new Button("Pagar");
    private final Button btnCancelar = new Button("Cancelar compra");
    private final Label mensaje = new Label();

    public VistaAsientos() {
        comboTipo.getItems().addAll(TipoBoleto.values());
        comboTipo.getSelectionModel().select(TipoBoleto.ADULTO);
        Estilos.primario(btnPagar);
        Estilos.secundario(btnAplicarTipo);
        Estilos.secundario(btnQuitar);
        Estilos.secundario(btnCancelar);
        mensaje.getStyleClass().add("mensaje");

        lblFuncion.getStyleClass().add("asientos-funcion");
        lblSala.getStyleClass().add("asientos-detalle");
        VBox izquierda = new VBox(10, grid);
        izquierda.getStyleClass().addAll("panel", "asientos-panel");
        izquierda.setPadding(new Insets(16));

        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabla.getColumns().addAll(
                columna("Asiento", "asiento", 90),
                columna("Tipo", "tipoBoleto", 130),
                columna("Precio", "precio", 90),
                columna("Código", "codigo", 160)
        );
        Label vacio = new Label("Todavía no hay boletos reservados.");
        vacio.getStyleClass().add("texto-ayuda");
        tabla.setPlaceholder(vacio);
        HBox tipos = new HBox(8, Estilos.campo("Tipo de boleto:"), comboTipo, btnAplicarTipo, btnQuitar);
        tipos.setAlignment(Pos.CENTER_LEFT);
        lblTotal.getStyleClass().add("total-label");
        HBox total = new HBox(10, lblTotal, btnPagar, btnCancelar);
        total.getStyleClass().add("asientos-total");
        total.setAlignment(Pos.CENTER_LEFT);
        VBox derecha = new VBox(10, Estilos.subtitulo("Boletos seleccionados"), tabla,
                new Separator(), tipos, total);
        derecha.getStyleClass().addAll("panel", "asientos-panel");
        derecha.setPadding(new Insets(16));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        HBox contenido = new HBox(16, izquierda, derecha);
        HBox.setHgrow(derecha, Priority.ALWAYS);
        contenido.setPadding(new Insets(0, 26, 0, 26));

        VBox cabecera = new VBox(6, Estilos.titulo("SELECCIÓN DE ASIENTOS"), lblFuncion, lblSala);
        cabecera.setPadding(new Insets(22, 26, 12, 26));
        root.setTop(cabecera);
        root.setCenter(contenido);
        root.setBottom(new HBox(mensaje));
        ((HBox) root.getBottom()).setPadding(new Insets(0, 26, 16, 26));
    }

    private TableColumn<Boleto, ?> columna(String titulo, String propiedad, int ancho) {
        TableColumn<Boleto, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        return col;
    }

    public BorderPane getRoot() { return root; }
    public Label getLblFuncion() { return lblFuncion; }
    public Label getLblSala() { return lblSala; }
    public GridPane getGrid() { return grid; }
    public TableView<Boleto> getTabla() { return tabla; }
    public ComboBox<TipoBoleto> getComboTipo() { return comboTipo; }
    public Button getBtnAplicarTipo() { return btnAplicarTipo; }
    public Button getBtnQuitar() { return btnQuitar; }
    public Label getLblTotal() { return lblTotal; }
    public Button getBtnPagar() { return btnPagar; }
    public Button getBtnCancelar() { return btnCancelar; }
    public Label getMensaje() { return mensaje; }
}
