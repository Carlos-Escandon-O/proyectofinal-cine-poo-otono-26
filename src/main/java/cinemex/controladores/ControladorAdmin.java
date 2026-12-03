package cinemex.controladores;

import cinemex.api.PeliculaApi;
import cinemex.modelo.Cine;
import cinemex.modelo.EstatusPelicula;
import cinemex.modelo.Pelicula;
import cinemex.modelo.Sala;
import cinemex.servicios.Resultado;
import cinemex.vistas.Estilos;
import cinemex.vistas.VistaAdmin;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Controlador de la pestana Administracion: CRUD de peliculas y programacion de funciones. */
public class ControladorAdmin {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ControladorPrincipal principal;
    private final VistaAdmin vista = new VistaAdmin();

    public ControladorAdmin(ControladorPrincipal principal) {
        this.principal = principal;
        vista.getTabla().getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> {
                    if (seleccionada != null) {
                        cargarFormulario(seleccionada);
                    }
                });
        vista.getComboCine().getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, cine) -> {
                    if (cine != null) {
                        cargarSalas(cine);
                    }
                });
        vista.getBtnGuardar().setOnAction(e -> guardarPelicula());
        vista.getBtnRetirar().setOnAction(e -> retirarPelicula());
        vista.getBtnImportar().setOnAction(e -> importarDeApi());
        vista.getBtnProgramar().setOnAction(e -> programarFuncion());
    }

    public VistaAdmin getVista() {
        return vista;
    }

    public void actualizar() {
        boolean admin = principal.getAutenticacion().esAdministrador();
        vista.getRoot().setDisable(!admin);
        if (!admin) {
            vista.getMensaje().setText("Inicia sesion como administrador (admin@cinemex.mx) para usar esta pestana.");
            return;
        }
        vista.getMensaje().setText("Catalogo local y programacion de funciones.");

        Resultado r = principal.getCatalogo().todasLasPeliculas();
        if (r.isOk()) {
            List<Pelicula> lista = r.getDato();
            vista.getTabla().setItems(FXCollections.observableArrayList(lista));
            List<Pelicula> enCartelera = lista.stream()
                    .filter(Pelicula::estaEnCartelera).toList();
            vista.getComboPelicula().setItems(FXCollections.observableArrayList(enCartelera));
            if (!enCartelera.isEmpty() && vista.getComboPelicula().getValue() == null) {
                vista.getComboPelicula().getSelectionModel().selectFirst();
            }
        }

        if (vista.getComboCine().getItems().isEmpty()) {
            Resultado c = principal.getCatalogo().showCines();
            if (c.isOk()) {
                List<Cine> cines = c.getDato();
                vista.getComboCine().setItems(FXCollections.observableArrayList(cines));
                if (!cines.isEmpty()) {
                    vista.getComboCine().getSelectionModel().selectFirst();
                }
            }
        } else if (vista.getComboCine().getValue() != null) {
            cargarSalas(vista.getComboCine().getValue());
        }
    }

    private void cargarFormulario(Pelicula p) {
        vista.getTitulo().setText(p.getTitulo() == null ? "" : p.getTitulo());
        vista.getSinopsis().setText(p.getSinopsis() == null ? "" : p.getSinopsis());
        vista.getDuracion().setText(String.valueOf(p.getDuracion()));
        vista.getGenero().setText(p.getGenero() == null ? "" : p.getGenero());
        vista.getDirector().setText(p.getDirector() == null ? "" : p.getDirector());
        if (p.getClasificacion() != null) {
            vista.getClasificacion().getSelectionModel().select(p.getClasificacion());
        }
        if (p.getEstatus() != null) {
            vista.getEstatus().getSelectionModel().select(p.getEstatus());
        }
        vista.getPosterPath().setText(p.getPosterPath() == null ? "" : p.getPosterPath());
    }

    private void cargarSalas(Cine cine) {
        Resultado r = principal.getCatalogo().salasDeCine(cine.getId());
        if (r.isOk()) {
            List<Sala> salas = r.getDato();
            vista.getComboSala().setItems(FXCollections.observableArrayList(salas));
            if (!salas.isEmpty()) {
                vista.getComboSala().getSelectionModel().selectFirst();
            }
        }
    }

    private void guardarPelicula() {
        Pelicula base = vista.getTabla().getSelectionModel().getSelectedItem();
        int duracion;
        try {
            duracion = Integer.parseInt(vista.getDuracion().getText().trim());
        } catch (NumberFormatException e) {
            avisar("La duracion debe ser un numero entero.", true);
            return;
        }
        Pelicula pelicula = new Pelicula();
        pelicula.setId(base == null ? 0 : base.getId());
        pelicula.setIdApi(base == null ? null : base.getIdApi());
        pelicula.setTitulo(vista.getTitulo().getText());
        pelicula.setSinopsis(vista.getSinopsis().getText());
        pelicula.setDuracion(duracion);
        pelicula.setGenero(vista.getGenero().getText());
        pelicula.setDirector(vista.getDirector().getText());
        pelicula.setClasificacion(vista.getClasificacion().getValue());
        pelicula.setEstatus(vista.getEstatus().getValue());
        pelicula.setPosterPath(vista.getPosterPath().getText());
        Resultado r = principal.getCatalogo().guardarPelicula(pelicula);
        avisar(r.getMensaje(), !r.isOk());
        if (r.isOk()) {
            limpiarFormulario();
            actualizar();
        }
    }

    private void retirarPelicula() {
        Pelicula pelicula = vista.getTabla().getSelectionModel().getSelectedItem();
        if (pelicula == null) {
            avisar("Selecciona una pelicula de la tabla.", true);
            return;
        }
        Resultado r = principal.getCatalogo().retirarPelicula(pelicula.getId());
        avisar(r.getMensaje(), !r.isOk());
        if (r.isOk()) {
            limpiarFormulario();
            actualizar();
        }
    }

    private void importarDeApi() {
        int id;
        try {
            id = Integer.parseInt(vista.getIdApi().getText().trim());
        } catch (NumberFormatException e) {
            avisar("Escribe un id numerico de pelicula.", true);
            return;
        }
        vista.getMensaje().setText("Consultando la API de Cinemex...");
        principal.getCatalogo().detalle(id).thenAccept(r -> Platform.runLater(() -> {
            if (!r.isOk()) {
                avisar(r.getMensaje(), true);
                return;
            }
            PeliculaApi fuente = r.getDato();
            Resultado importacion = principal.getCatalogo().importarDeApi(fuente);
            avisar(importacion.getMensaje(), !importacion.isOk());
            if (importacion.isOk()) {
                actualizar();
            }
        }));
    }

    private void programarFuncion() {
        Pelicula pelicula = vista.getComboPelicula().getValue();
        Sala sala = vista.getComboSala().getValue();
        LocalDateTime fechaHora;
        double precio;
        try {
            fechaHora = LocalDateTime.parse(vista.getFechaHora().getText().trim(), FORMATO);
            precio = Double.parseDouble(vista.getPrecio().getText().trim());
        } catch (DateTimeParseException | NumberFormatException e) {
            avisar("Usa el formato yyyy-MM-dd HH:mm y un precio numerico.", true);
            return;
        }
        Resultado r = principal.getCatalogo().programarFuncion(pelicula, sala, fechaHora,
                vista.getIdioma().getValue(), vista.getFormato().getValue(), precio);
        avisar(r.getMensaje(), !r.isOk());
        if (r.isOk()) {
            vista.getFechaHora().clear();
            principal.mensaje(r.getMensaje());
        }
    }

    private void limpiarFormulario() {
        vista.getTabla().getSelectionModel().clearSelection();
        vista.getTitulo().clear();
        vista.getSinopsis().clear();
        vista.getDuracion().setText("90");
        vista.getGenero().clear();
        vista.getDirector().clear();
        vista.getPosterPath().clear();
        vista.getIdApi().clear();
        if (vista.getEstatus().getItems().contains(EstatusPelicula.EN_CARTELERA)) {
            vista.getEstatus().getSelectionModel().select(EstatusPelicula.EN_CARTELERA);
        }
    }

    private void avisar(String mensaje, boolean error) {
        vista.getMensaje().setText(mensaje);
        principal.mensaje(mensaje);
        if (error) {
            Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK);
            Estilos.dialogo(alerta.getDialogPane());
            alerta.showAndWait();
        }
    }
}
