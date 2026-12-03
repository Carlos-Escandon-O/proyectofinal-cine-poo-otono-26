package cinemex.controladores;

import cinemex.modelo.Asiento;
import cinemex.modelo.Boleto;
import cinemex.modelo.Compra;
import cinemex.modelo.Funcion;
import cinemex.modelo.MetodoPago;
import cinemex.modelo.Pelicula;
import cinemex.modelo.TipoBoleto;
import cinemex.servicios.Resultado;
import cinemex.vistas.Estilos;
import cinemex.vistas.VistaAsientos;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Controlador de la pestana Asientos: reserva, cambio de tipo, pago y cancelacion. */
public class ControladorAsientos {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ControladorPrincipal principal;
    private final VistaAsientos vista = new VistaAsientos();
    private final Map<Integer, Button> botones = new HashMap<>();
    private final Set<Integer> ocupados = new HashSet<>();

    private Funcion funcion;
    private Compra compra;

    public ControladorAsientos(ControladorPrincipal principal) {
        this.principal = principal;
        vista.getBtnAplicarTipo().setOnAction(e -> aplicarTipo());
        vista.getBtnQuitar().setOnAction(e -> quitarBoleto());
        vista.getBtnPagar().setOnAction(e -> pagar());
        vista.getBtnCancelar().setOnAction(e -> cancelar());
    }

    public VistaAsientos getVista() {
        return vista;
    }

    public void actualizar() {
        if (funcion != null) {
            cargarAsientos();
            refrescarBoletos();
        }
    }

    public void preparar(Funcion funcionSeleccionada) {
        if (funcionSeleccionada == null) {
            return;
        }
        if (compra != null) {
            principal.getCompras().cancelarCompra(compra);
            compra = null;
        }
        this.funcion = funcionSeleccionada;
        actualizarEncabezado();
        cargarAsientos();
        refrescarBoletos();

        // El mapa se muestra siempre; la reserva solo se inicia si hay cliente.
        if (principal.getAutenticacion().getClienteActual() == null) {
            aviso("Inicia sesión como cliente en 'Mi cuenta' para reservar. Ya puedes ver el mapa de asientos.");
            return;
        }
        if (funcion.getFechaHora() == null
                || !funcion.getFechaHora().isAfter(java.time.LocalDateTime.now())) {
            aviso("Esa función ya pasó. Elige un horario futuro en Horarios.");
            return;
        }
        if (funcion.getPelicula() == null || !funcion.getPelicula().estaEnCartelera()) {
            aviso("La película ya no está en cartelera.");
            return;
        }
        Resultado r = principal.getCompras().iniciarCompra(funcion);
        if (!r.isOk()) {
            aviso(r.getMensaje());
            return;
        }
        this.compra = r.getDato();
        refrescarBoletos();
        aviso(r.getMensaje());
    }

    private void actualizarEncabezado() {
        Pelicula titulo = funcion.getPelicula();
        vista.getLblFuncion().setText((titulo == null ? "Pelicula" : titulo.getTitulo())
                + "  |  " + (funcion.getFechaHora() == null ? "" : funcion.getFechaHora().format(FORMATO)));
        vista.getLblSala().setText((funcion.getSala() == null ? "Sala" : funcion.getSala())
                + "  |  " + funcion.getIdioma()
                + "  |  " + funcion.getFormato() + "  |  Precio base $" + funcion.getPrecioBase());
    }

    private void cargarAsientos() {
        if (funcion == null) {
            return;
        }
        Resultado r = principal.getCatalogo().asientosDeSala(funcion.getSala().getId());
        if (!r.isOk()) {
            aviso(r.getMensaje());
            return;
        }
        List<Asiento> asientos = r.getDato();
        ocupados.clear();
        ocupados.addAll(principal.getCompras().asientosOcupados(funcion.getId()));
        botones.clear();
        GridPane grid = vista.getGrid();
        grid.getChildren().clear();
        grid.getStyleClass().setAll("seat-grid");

        int columnas = Math.max(funcion.getSala().getColumnas(), 1);
        for (int c = 1; c <= columnas; c++) {
            grid.add(new Label(String.valueOf(c)), c, 0);
        }
        for (Asiento asiento : asientos) {
            char fila = asiento.getFila();
            grid.add(new Label(String.valueOf(fila)), 0, fila - 'A' + 1);
            Button b = new Button(fila + String.valueOf(asiento.getNumero()));
            b.setUserData(asiento);
            b.setOnAction(e -> alternarAsiento(asiento));
            botones.put(asiento.getId(), b);
            grid.add(b, asiento.getNumero() + 1, fila - 'A' + 1);
        }
        actualizarEstilos();
    }

    private void alternarAsiento(Asiento asiento) {
        if (principal.getAutenticacion().getClienteActual() == null) {
            aviso("Inicia sesión como cliente en 'Mi cuenta' para reservar asientos.");
            return;
        }
        if (compra == null) {
            aviso("Elige un horario futuro en Horarios y pulsa 'Elegir asientos'.");
            return;
        }
        Boleto existente = null;
        for (Boleto boleto : compra.getBoletos()) {
            if (boleto.getAsiento().getId() == asiento.getId()) {
                existente = boleto;
                break;
            }
        }
        Resultado r = existente == null
                ? principal.getCompras().agregarBoleto(compra, asiento, tipoSeleccionado())
                : principal.getCompras().quitarBoleto(compra, existente);
        aviso(r.getMensaje());
        refrescarBoletos();
    }

    private TipoBoleto tipoSeleccionado() {
        TipoBoleto tipo = vista.getComboTipo().getValue();
        return tipo == null ? TipoBoleto.ADULTO : tipo;
    }

    private void aplicarTipo() {
        if (compra == null) {
            aviso("No hay una compra activa.");
            return;
        }
        Boleto boleto = vista.getTabla().getSelectionModel().getSelectedItem();
        if (boleto == null) {
            aviso("Selecciona un boleto de la tabla.");
            return;
        }
        Resultado r = principal.getCompras().cambiarTipoBoleto(compra, boleto, tipoSeleccionado());
        aviso(r.getMensaje());
        refrescarBoletos();
    }

    private void quitarBoleto() {
        if (compra == null) {
            aviso("No hay una compra activa.");
            return;
        }
        Boleto boleto = vista.getTabla().getSelectionModel().getSelectedItem();
        if (boleto == null) {
            aviso("Selecciona un boleto de la tabla.");
            return;
        }
        Resultado r = principal.getCompras().quitarBoleto(compra, boleto);
        aviso(r.getMensaje());
        refrescarBoletos();
    }

    private void pagar() {
        if (compra == null) {
            aviso("Selecciona un horario y reserva al menos un asiento.");
            return;
        }
        if (compra.getBoletos().isEmpty()) {
            aviso("Reserva al menos un asiento antes de pagar.");
            return;
        }

        ChoiceBox<MetodoPago> metodo = new ChoiceBox<>(FXCollections.observableArrayList(MetodoPago.values()));
        metodo.getSelectionModel().select(MetodoPago.TARJETA_DEBITO);
        TextField ultimos4 = new TextField();
        ultimos4.setPromptText("Ultimos 4 digitos");
        CheckBox aprobar = new CheckBox("Simular pago aprobado");
        aprobar.setSelected(true);
        GridPane contenido = new GridPane(8, 8);
        contenido.add(new Label("Metodo de pago:"), 0, 0);
        contenido.add(metodo, 1, 0);
        contenido.add(new Label("Ultimos 4 digitos:"), 0, 1);
        contenido.add(ultimos4, 1, 1);
        contenido.add(aprobar, 1, 2);
        contenido.add(new Label("DEMO: pago simulado, sin pagos reales. No metas una tarjeta real."), 0, 3, 2, 1);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(principal.getStage());
        dialogo.setTitle("Pago");
        dialogo.setHeaderText("Total a pagar: $" + compra.calcularTotal());
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogo.getDialogPane().setContent(contenido);
        Estilos.dialogo(dialogo.getDialogPane());
        if (dialogo.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        Resultado r = principal.getCompras().pagar(compra, metodo.getValue(), ultimos4.getText(), aprobar.isSelected());
        Alert alerta = new Alert(r.isOk() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                r.getMensaje(), ButtonType.OK);
        Estilos.dialogo(alerta.getDialogPane());
        alerta.showAndWait();
        if (r.isOk()) {
            compra = null;
            vista.getTabla().getItems().clear();
            vista.getLblTotal().setText("Total: $0.00");
            cargarAsientos();
            principal.actualizarCuenta();
        } else if (!principal.getAutenticacion().haySesion()
                || compra.getEstatus() != cinemex.modelo.EstatusCompra.PENDIENTE) {
            compra = null;
            cargarAsientos();
        }
        aviso(r.getMensaje());
    }

    private void cancelar() {
        if (compra == null) {
            aviso("No hay una compra activa.");
            return;
        }
        Resultado r = principal.getCompras().cancelarCompra(compra);
        compra = null;
        vista.getTabla().getItems().clear();
        vista.getLblTotal().setText("Total: $0.00");
        cargarAsientos();
        aviso(r.getMensaje());
        principal.actualizarCuenta();
    }

    private void refrescarBoletos() {
        List<Boleto> boletos = compra == null ? new ArrayList<>() : new ArrayList<>(compra.getBoletos());
        vista.getTabla().setItems(FXCollections.observableArrayList(boletos));
        java.math.BigDecimal total = compra == null
                ? java.math.BigDecimal.ZERO : compra.calcularTotal();
        vista.getLblTotal().setText("Total: $" + total);
        actualizarEstilos();
    }

    private void actualizarEstilos() {
        Set<Integer> reservados = new HashSet<>();
        if (compra != null) {
            for (Boleto boleto : compra.getBoletos()) {
                reservados.add(boleto.getAsiento().getId());
            }
        }
        for (Map.Entry<Integer, Button> entry : botones.entrySet()) {
            Button b = entry.getValue();
            Asiento asiento = (Asiento) b.getUserData();
            String id = asiento.getFila() + String.valueOf(asiento.getNumero());
            boolean ocupado = ocupados.contains(entry.getKey()) && !reservados.contains(entry.getKey());
            boolean reservado = reservados.contains(entry.getKey());
            b.getStyleClass().setAll("asiento",
                    ocupado ? "asiento-ocupado" : reservado ? "asiento-reservado" : "asiento-libre");
            b.setText(ocupado ? "× " + id : reservado ? "✓ " + id : id);
            b.setDisable(ocupado);
        }
    }

    private void aviso(String mensaje) {
        vista.getMensaje().setText(mensaje);
        principal.mensaje(mensaje);
    }
}
