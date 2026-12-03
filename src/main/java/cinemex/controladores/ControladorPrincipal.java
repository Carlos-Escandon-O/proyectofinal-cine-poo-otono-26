package cinemex.controladores;

import cinemex.modelo.Funcion;
import cinemex.modelo.Pelicula;
import cinemex.servicios.ServicioAutenticacion;
import cinemex.servicios.ServicioCatalogo;
import cinemex.servicios.ServicioCompra;
import cinemex.servicios.ServicioImportacionAuto;
import cinemex.vistas.Estilos;
import cinemex.vistas.VistaAcercaDe;
import cinemex.vistas.VistaPrincipal;
import cinemex.modelo.Usuario;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Tab;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ControladorPrincipal {
    private final Stage stage;
    private final ServicioAutenticacion autenticacion;
    private final ServicioCatalogo catalogo;
    private final ServicioCompra compras;
    private final VistaPrincipal vista = new VistaPrincipal();

    private ControladorCartelera controladorCartelera;
    private ControladorFunciones controladorFunciones;
    private ControladorAsientos controladorAsientos;
    private ControladorCuenta controladorCuenta;
    private ControladorAdmin controladorAdmin;

    public ControladorPrincipal(Stage stage, ServicioAutenticacion autenticacion,
                                ServicioCatalogo catalogo, ServicioCompra compras) {
        this.stage = stage;
        this.autenticacion = autenticacion;
        this.catalogo = catalogo;
        this.compras = compras;
    }

    public void iniciar() {
        controladorCartelera = new ControladorCartelera(this);
        controladorFunciones = new ControladorFunciones(this);
        controladorAsientos = new ControladorAsientos(this);
        controladorCuenta = new ControladorCuenta(this);
        controladorAdmin = new ControladorAdmin(this);

        vista.getPestanas().getTabs().addAll(
                new Tab("CARTELERA", controladorCartelera.getVista().getRoot()),
                new Tab("HORARIOS", controladorFunciones.getVista().getRoot()),
                new Tab("ASIENTOS", controladorAsientos.getVista().getRoot()),
                new Tab("MI CUENTA", controladorCuenta.getVista().getRoot()),
                new Tab("ADMINISTRACIÓN", controladorAdmin.getVista().getRoot()),
                new Tab("ACERCA DE", new VistaAcercaDe().getRoot())
        );
        vista.getPestanas().getSelectionModel().selectedIndexProperty()
                .addListener((obs, anterior, actual) -> actualizarTab(actual.intValue()));

        stage.setTitle("Cinemex - Proyecto final POO");
        Scene escena = new Scene(vista.getRoot(), 1280, 820);
        escena.getStylesheets().add(getClass().getResource("/cinemex.css").toExternalForm());
        stage.setScene(escena);
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.show();

        compras.expirarPendientes();
        controladorCartelera.actualizar();
        controladorFunciones.actualizar();
        controladorCuenta.actualizar();
        controladorAdmin.actualizar();
        importarAlIniciar();
    }

    /** Importa el catalogo completo de la API en segundo plano al abrir la app. */
    private void importarAlIniciar() {
        mensaje("Importando peliculas de la API de Cinemex...");
        new ServicioImportacionAuto().importarTodo().thenAccept(resultado ->
                Platform.runLater(() -> {
                    mensaje(resultado.getMensaje());
                    if (resultado.isOk()) {
                        controladorCartelera.recargar();
                        actualizarFunciones();
                        controladorAdmin.actualizar();
                    }
                }));
    }

    private void actualizarTab(int indice) {
        animarEntrada(indice);
        switch (indice) {
            case 0 -> controladorCartelera.actualizar();
            case 1 -> controladorFunciones.actualizar();
            case 2 -> controladorAsientos.actualizar();
            case 3 -> controladorCuenta.actualizar();
            case 4 -> controladorAdmin.actualizar();
            default -> { }
        }
    }

    /** Transicion breve al cambiar de pestana; no altera el contenido ni el foco. */
    private void animarEntrada(int indice) {
        if (indice < 0 || indice >= vista.getPestanas().getTabs().size()) {
            return;
        }
        Tab tab = vista.getPestanas().getTabs().get(indice);
        if (tab.getContent() == null) {
            return;
        }
        FadeTransition fundido = new FadeTransition(Duration.millis(150), tab.getContent());
        fundido.setFromValue(0.55);
        fundido.setToValue(1);
        fundido.play();
    }

    public void mostrarFunciones(Pelicula pelicula) {
        vista.getPestanas().getSelectionModel().select(1);
        controladorFunciones.filtrar(pelicula);
    }

    public void mostrarAsientos(Funcion funcion) {
        vista.getPestanas().getSelectionModel().select(2);
        controladorAsientos.preparar(funcion);
    }

    public void actualizarFunciones() {
        if (controladorFunciones != null) {
            controladorFunciones.recargarPeliculas();
        }
    }

    public void actualizarCuenta() {
        controladorCuenta.actualizar();
        controladorAdmin.actualizar();
        Usuario usuario = autenticacion.getUsuarioActual();
        vista.getUsuario().setText(usuario == null ? "Invitado" : usuario.getNombre());
    }

    public void mensaje(String texto) {
        vista.getEstado().setText(texto);
    }

    public void error(String texto) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, texto, ButtonType.OK);
        Estilos.dialogo(alerta.getDialogPane());
        alerta.showAndWait();
    }

    public Stage getStage() { return stage; }
    public ServicioAutenticacion getAutenticacion() { return autenticacion; }
    public ServicioCatalogo getCatalogo() { return catalogo; }
    public ServicioCompra getCompras() { return compras; }
    public VistaPrincipal getVista() { return vista; }
}
