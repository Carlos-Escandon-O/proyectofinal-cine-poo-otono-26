package cinemex.controladores;

import cinemex.modelo.Compra;
import cinemex.modelo.EstatusCompra;
import cinemex.modelo.Usuario;
import cinemex.servicios.Resultado;
import cinemex.vistas.Estilos;
import cinemex.vistas.VistaCuenta;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.List;

/** Controlador de la pestana Mi cuenta: autenticacion, registro e historial. */
public class ControladorCuenta {
    private final ControladorPrincipal principal;
    private final VistaCuenta vista = new VistaCuenta();

    public ControladorCuenta(ControladorPrincipal principal) {
        this.principal = principal;
        vista.getBtnIniciar().setOnAction(e -> iniciarSesion());
        vista.getBtnRegistrar().setOnAction(e -> registrar());
        vista.getBtnCerrar().setOnAction(e -> cerrarSesion());
        vista.getBtnCancelarCompra().setOnAction(e -> cancelarCompra());
    }

    public VistaCuenta getVista() {
        return vista;
    }

    public void actualizar() {
        Usuario usuario = principal.getAutenticacion().getUsuarioActual();
        if (usuario == null) {
            vista.getRoot().setCenter(vista.getPanelLogin());
            vista.getMensaje().setText("");
            return;
        }
        vista.getRoot().setCenter(vista.getPanelSesion());
        String rol = principal.getAutenticacion().esAdministrador() ? "Administrador" : "Cliente";
        vista.getLblSesion().setText(usuario.getNombre() + " (" + rol + ") - " + usuario.getCorreo());
        Resultado r = principal.getCompras().historial();
        if (r.isOk()) {
            List<Compra> compras = r.getDato();
            vista.getTabla().setItems(FXCollections.observableArrayList(compras));
        } else {
            vista.getTabla().getItems().clear();
        }
    }

    private void iniciarSesion() {
        Resultado r = principal.getAutenticacion().iniciarSesion(
                vista.getCorreo().getText(), vista.getContrasena().getText());
        vista.getMensaje().setText(r.getMensaje());
        principal.mensaje(r.getMensaje());
        if (r.isOk()) {
            vista.getContrasena().clear();
            principal.actualizarCuenta();
        }
    }

    private void registrar() {
        Resultado r = principal.getAutenticacion().registrar(
                vista.getNombre().getText(), vista.getCorreo().getText(), vista.getContrasena().getText());
        vista.getMensaje().setText(r.getMensaje());
        principal.mensaje(r.getMensaje());
        if (r.isOk()) {
            vista.getNombre().clear();
            vista.getContrasena().clear();
            principal.actualizarCuenta();
        }
    }

    private void cerrarSesion() {
        principal.getAutenticacion().cerrarSesion();
        vista.getCorreo().clear();
        vista.getContrasena().clear();
        actualizar();
        principal.mensaje("Sesion cerrada.");
        principal.actualizarCuenta();
    }

    private void cancelarCompra() {
        Compra compra = vista.getTabla().getSelectionModel().getSelectedItem();
        if (compra == null) {
            aviso("Selecciona una compra del historial.");
            return;
        }
        if (compra.getEstatus() != EstatusCompra.PENDIENTE) {
            aviso("Solo se pueden cancelar compras pendientes.");
            return;
        }
        Resultado r = principal.getCompras().cancelarCompra(compra);
        Alert alerta = new Alert(r.isOk() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                r.getMensaje(), ButtonType.OK);
        Estilos.dialogo(alerta.getDialogPane());
        alerta.showAndWait();
        actualizar();
    }

    private void aviso(String mensaje) {
        vista.getMensaje().setText(mensaje);
        principal.mensaje(mensaje);
    }
}
