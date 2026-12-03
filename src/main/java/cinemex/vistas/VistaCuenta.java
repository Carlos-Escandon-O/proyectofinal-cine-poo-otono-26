package cinemex.vistas;

import cinemex.modelo.Compra;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class VistaCuenta {
    private final BorderPane root = new BorderPane();
    private final VBox panelLogin = new VBox(10);
    private final VBox panelSesion = new VBox(10);
    private final TextField nombre = new TextField();
    private final TextField correo = new TextField();
    private final PasswordField contrasena = new PasswordField();
    private final Button btnIniciar = new Button("Iniciar sesion");
    private final Button btnRegistrar = new Button("Crear cuenta");
    private final Label lblSesion = new Label();
    private final Button btnCerrar = new Button("Cerrar sesion");
    private final TableView<Compra> tabla = new TableView<>();
    private final Button btnCancelarCompra = new Button("Cancelar compra pendiente");
    private final Label mensaje = new Label();

    public VistaCuenta() {
        Estilos.primario(btnIniciar);
        Estilos.primario(btnRegistrar);
        Estilos.secundario(btnCerrar);
        Estilos.secundario(btnCancelarCompra);
        mensaje.getStyleClass().add("mensaje");
        panelLogin.getStyleClass().addAll("panel", "login-panel");
        panelSesion.getStyleClass().addAll("panel", "sesion-panel");
        panelLogin.setMaxWidth(640);
        panelLogin.setMaxHeight(Region.USE_PREF_SIZE);

        HBox filaNombre = new HBox(10, Estilos.campo("Nombre:"), nombre);
        HBox filaCorreo = new HBox(10, Estilos.campo("Correo:"), correo);
        HBox filaPass = new HBox(10, Estilos.campo("Contraseña:"), contrasena);
        HBox botones = new HBox(8, btnIniciar, btnRegistrar);
        filaNombre.getStyleClass().add("form-row");
        filaCorreo.getStyleClass().add("form-row");
        filaPass.getStyleClass().add("form-row");
        Label ayuda = new Label("Inicia sesión o crea una cuenta para comprar boletos.");
        ayuda.getStyleClass().add("texto-ayuda");
        ayuda.setWrapText(true);
        panelLogin.getChildren().addAll(Estilos.titulo("MI CUENTA"), ayuda,
                filaNombre, filaCorreo, filaPass, botones, mensaje);
        filaNombre.setAlignment(Pos.CENTER_LEFT);
        filaCorreo.setAlignment(Pos.CENTER_LEFT);
        filaPass.setAlignment(Pos.CENTER_LEFT);
        nombre.setPrefWidth(320);
        correo.setPrefWidth(320);
        contrasena.setPrefWidth(320);

        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tabla.getColumns().addAll(
                columna("Folio", "id", 70),
                columna("Funcion", "funcion", 230),
                columna("Estatus", "estatus", 120),
                columna("Fecha", "fechaCreacion", 160),
                columna("Total", "total", 100)
        );
        Label vacio = new Label("Aun no tienes compras.");
        vacio.getStyleClass().add("texto-ayuda");
        tabla.setPlaceholder(vacio);
        lblSesion.setWrapText(true);
        HBox sesionCabecera = new HBox(14, lblSesion, btnCerrar);
        sesionCabecera.getStyleClass().add("sesion-cabecera");
        sesionCabecera.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(lblSesion, Priority.ALWAYS);
        panelSesion.getChildren().addAll(Estilos.titulo("MI CUENTA"),
                sesionCabecera,
                new Separator(), Estilos.subtitulo("Historial de compras"), tabla, btnCancelarCompra);
        panelSesion.setPadding(new Insets(20));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        root.setPadding(new Insets(24, 46, 24, 46));
        root.setCenter(panelLogin);
    }

    private TableColumn<Compra, ?> columna(String titulo, String propiedad, int ancho) {
        TableColumn<Compra, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        return col;
    }

    public BorderPane getRoot() { return root; }
    public VBox getPanelLogin() { return panelLogin; }
    public VBox getPanelSesion() { return panelSesion; }
    public TextField getNombre() { return nombre; }
    public TextField getCorreo() { return correo; }
    public PasswordField getContrasena() { return contrasena; }
    public Button getBtnIniciar() { return btnIniciar; }
    public Button getBtnRegistrar() { return btnRegistrar; }
    public Label getLblSesion() { return lblSesion; }
    public Button getBtnCerrar() { return btnCerrar; }
    public TableView<Compra> getTabla() { return tabla; }
    public Button getBtnCancelarCompra() { return btnCancelarCompra; }
    public Label getMensaje() { return mensaje; }
}
