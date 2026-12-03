package cinemex.controladores;

import cinemex.api.PeliculaApi;
import cinemex.api.RespuestaApi;
import cinemex.modelo.Cine;
import cinemex.modelo.Clasificacion;
import cinemex.modelo.EstatusPelicula;
import cinemex.modelo.Funcion;
import cinemex.modelo.Pelicula;
import cinemex.servicios.Resultado;
import cinemex.vistas.VistaFunciones;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Controlador de la pestana Horarios: filtra funciones por pelicula, cine y fecha. */
public class ControladorFunciones {
    private static final int DIAS = 15;

    private final ControladorPrincipal principal;
    private final VistaFunciones vista = new VistaFunciones();
    private boolean cargandoApi;

    public ControladorFunciones(ControladorPrincipal principal) {
        this.principal = principal;
        vista.getBtnBuscar().setOnAction(e -> buscar());
        vista.getBtnTodas().setOnAction(e -> mostrarTodas());
        vista.getBtnElegir().setOnAction(e -> elegir());
    }

    public VistaFunciones getVista() {
        return vista;
    }

    public void actualizar() {
        if (vista.getComboPelicula().getItems().isEmpty() && !cargandoApi) {
            cargarPeliculas();
        }
        if (vista.getComboCine().getItems().isEmpty()) {
            Resultado r = principal.getCatalogo().showCines();
            if (r.isOk()) {
                List<Cine> lista = r.getDato();
                vista.getComboCine().setItems(FXCollections.observableArrayList(lista));
                if (!lista.isEmpty()) {
                    vista.getComboCine().getSelectionModel().selectFirst();
                }
            }
        }
        // La tabla debe mostrar horarios desde el momento en que se abre la pestana.
        mostrarTodas();
    }

    /** Recarga el selector tras importar una pelicula desde la API. */
    public void recargarPeliculas() {
        cargarPeliculas();
    }

    /** Locales de MySQL primero y, ademas, cartelera actual de la API. */
    private void cargarPeliculas() {
        Resultado local = principal.getCatalogo().todasLasPeliculas();
        List<Pelicula> base = local.isOk() ? local.<List<Pelicula>>getDato() : List.of();
        ObservableList<Pelicula> items = FXCollections.observableArrayList(base);
        vista.getComboPelicula().setItems(items);
        if (!items.isEmpty()) {
            vista.getComboPelicula().getSelectionModel().selectFirst();
        }

        cargandoApi = true;
        principal.getCatalogo().enCartelera(1).thenAccept(r -> Platform.runLater(() -> {
            cargandoApi = false;
            if (!r.isOk()) {
                return;
            }
            RespuestaApi<PeliculaApi> respuesta = r.getDato();
            List<PeliculaApi> resultados = respuesta.getResultados() == null
                    ? List.of() : respuesta.getResultados();
            Set<String> vistos = new HashSet<>();
            for (Pelicula pelicula : items) {
                vistos.add(normalizar(pelicula.getTitulo()));
            }
            for (PeliculaApi peliculaApi : resultados) {
                if (vistos.add(normalizar(peliculaApi.getTitulo()))) {
                    items.add(aPelicula(peliculaApi));
                }
            }
            String actual = vista.getMensaje().getText();
            if (actual == null || actual.isBlank()) {
                vista.getMensaje().setText(items.size() + " películas disponibles (locales + API).");
            }
        }));
    }

    /** Muestra todas las funciones programadas en los proximos 15 dias. */
    private void mostrarTodas() {
        Resultado r = principal.getCatalogo().todasLasFunciones(DIAS);
        vista.getMensaje().setText(r.getMensaje());
        principal.mensaje(r.getMensaje());
        if (r.isOk()) {
            vista.getTabla().setItems(FXCollections.observableArrayList(r.<List<Funcion>>getDato()));
        } else {
            vista.getTabla().getItems().clear();
        }
    }

    /** Muestra los horarios de una pelicula en los proximos 15 dias, sin depender de un dia exacto. */
    private void mostrarPelicula(Pelicula pelicula) {
        if (pelicula == null) {
            return;
        }
        if (pelicula.getId() < 0) {
            String mensaje = "Esa película viene de la API y aún no tiene funciones programadas en MySQL.";
            vista.getMensaje().setText(mensaje);
            principal.mensaje(mensaje);
            vista.getTabla().getItems().clear();
            return;
        }
        Resultado r = principal.getCatalogo().funcionesProximasDePelicula(pelicula.getId(), DIAS);
        vista.getMensaje().setText(r.getMensaje());
        principal.mensaje(r.getMensaje());
        if (r.isOk()) {
            vista.getTabla().setItems(FXCollections.observableArrayList(r.<List<Funcion>>getDato()));
        } else {
            vista.getTabla().getItems().clear();
        }
    }

    public void filtrar(Pelicula pelicula) {
        if (pelicula == null) {
            return;
        }
        boolean encontrada = false;
        ObservableList<Pelicula> items = vista.getComboPelicula().getItems();
        for (int i = 0; i < items.size(); i++) {
            Pelicula actual = items.get(i);
            if (actual.getId() == pelicula.getId() || mismoTitulo(actual, pelicula)) {
                items.set(i, pelicula);
                vista.getComboPelicula().getSelectionModel().select(pelicula);
                encontrada = true;
                break;
            }
        }
        if (!encontrada) {
            items.add(pelicula);
            vista.getComboPelicula().getSelectionModel().select(pelicula);
        }
        vista.getFecha().setValue(LocalDate.now());
        mostrarPelicula(pelicula);
    }

    private void buscar() {
        Pelicula pelicula = vista.getComboPelicula().getValue();
        Cine cine = vista.getComboCine().getValue();
        LocalDate fecha = vista.getFecha().getValue();
        if (pelicula == null || cine == null || fecha == null) {
            vista.getMensaje().setText("Selecciona película, cine y fecha.");
            return;
        }
        if (pelicula.getId() < 0) {
            String mensaje = "Esa película viene de la API y aún no tiene funciones programadas en MySQL.";
            vista.getMensaje().setText(mensaje);
            principal.mensaje(mensaje);
            vista.getTabla().getItems().clear();
            return;
        }
        Resultado r = principal.getCatalogo().funciones(pelicula.getId(), cine.getId(), fecha);
        if (r.isOk() && (r.getDato() == null || r.<List<Funcion>>getDato().isEmpty())) {
            Resultado alt = principal.getCatalogo().funcionesProximasDePelicula(pelicula.getId(), DIAS);
            List<Funcion> alternativas = alt.isOk() ? alt.<List<Funcion>>getDato() : List.of();
            if (!alternativas.isEmpty()) {
                String mensaje = "Sin horarios el " + fecha + " en " + cine.getNombre()
                        + ". Mostrando los próximos " + alternativas.size() + " horarios de la película.";
                r = Resultado.exito(mensaje, alternativas);
            }
        }
        vista.getMensaje().setText(r.getMensaje());
        principal.mensaje(r.getMensaje());
        if (r.isOk()) {
            vista.getTabla().setItems(FXCollections.observableArrayList(r.<List<Funcion>>getDato()));
        } else {
            vista.getTabla().getItems().clear();
        }
    }

    private void elegir() {
        Funcion funcion = vista.getTabla().getSelectionModel().getSelectedItem();
        if (funcion == null) {
            vista.getMensaje().setText("Selecciona un horario para elegir asientos.");
            return;
        }
        principal.mostrarAsientos(funcion);
    }

    private Pelicula aPelicula(PeliculaApi t) {
        Pelicula p = new Pelicula();
        p.setId(-t.getId());
        p.setIdApi(t.getId());
        p.setTitulo(t.getTitulo());
        p.setSinopsis(t.getSinopsis());
        p.setDuracion(t.getDuracion() > 0 ? t.getDuracion() : 90);
        p.setGenero(t.getGeneroPrincipal());
        p.setDirector(t.getDirector());
        p.setClasificacion(t.isAdulto() ? Clasificacion.D : Clasificacion.B);
        p.setEstatus(EstatusPelicula.EN_CARTELERA);
        p.setPosterPath(t.getPosterPath());
        return p;
    }

    private boolean mismoTitulo(Pelicula a, Pelicula b) {
        String tituloA = normalizar(a.getTitulo());
        String tituloB = normalizar(b.getTitulo());
        return !tituloA.isEmpty() && tituloA.equals(tituloB);
    }

    private String normalizar(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
    }
}
