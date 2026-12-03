package cinemex.controladores;

import cinemex.api.GeneroApi;
import cinemex.api.PeliculaApi;
import cinemex.api.RespuestaApi;
import cinemex.modelo.Clasificacion;
import cinemex.modelo.EstatusPelicula;
import cinemex.modelo.Pelicula;
import cinemex.servicios.Resultado;
import cinemex.util.AlmacenPosters;
import cinemex.vistas.Estilos;
import cinemex.vistas.VistaCartelera;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Controlador de la pestana Cartelera: catalogo local y los endpoints de la API de Cinemex. */
public class ControladorCartelera {
    private enum Modo { LOCAL, LOCAL_BUSCAR, API_POPULARES, API_CARTELERA, API_PROXIMOS, API_BUSCAR }

    private final ControladorPrincipal principal;
    private final VistaCartelera vista = new VistaCartelera();

    private Modo modo = Modo.LOCAL;
    private int paginaLocal;
    private int paginaApi = 1;
    private int paginasApi = 1;
    private boolean cargando;
    private final List<PeliculaApi> apiActuales = new ArrayList<>();
    private final List<Pelicula> filasCompletas = new ArrayList<>();

    public ControladorCartelera(ControladorPrincipal principal) {
        this.principal = principal;
        configurarEventos();
        cargarGeneros();
    }

    private void configurarEventos() {
        vista.getBtnEnCartelera().setOnAction(e -> cargarLocal(0));
        vista.getBtnPopulares().setOnAction(e -> cargarApi(Modo.API_POPULARES, 1));
        vista.getBtnProximos().setOnAction(e -> cargarApi(Modo.API_PROXIMOS, 1));
        vista.getBtnBuscarApi().setOnAction(e -> cargarApi(Modo.API_BUSCAR, 1));
        vista.getBtnBuscarLocal().setOnAction(e -> {
            modo = Modo.LOCAL_BUSCAR;
            Resultado r = principal.getCatalogo().buscarLocal(vista.getBusqueda().getText());
            if (r.isOk()) {
                List<Pelicula> lista = r.getDato();
                apiActuales.clear();
                filasCompletas.clear();
                filasCompletas.addAll(lista);
                mostrarFilas();
                actualizarPaginas(1, 1, r.getMensaje());
            } else {
                mostrarError(r.getMensaje());
            }
        });
        vista.getBtnAnterior().setOnAction(e -> irPagina(paginaActual() - 1));
        vista.getBtnSiguiente().setOnAction(e -> irPagina(paginaActual() + 1));
        vista.getComboGenero().setOnAction(e -> mostrarFilas());
        vista.getTabla().getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> actualizarPoster(seleccionada));

        vista.getBtnDetalle().setOnAction(e -> verDetalle());
        vista.getBtnImportar().setOnAction(e -> importarSeleccionada());
        vista.getBtnHorarios().setOnAction(e -> verHorarios());
    }

    /** Generos derivados de las peliculas devueltas por la API, usados como filtro. */
    private void cargarGeneros() {
        principal.getCatalogo().generos().thenAccept(r -> Platform.runLater(() -> {
            if (r.isOk()) {
                List<GeneroApi> generos = r.getDato();
                List<String> nombres = new ArrayList<>();
                for (GeneroApi genero : generos) {
                    nombres.add(genero.getNombre());
                }
                vista.getComboGenero().setItems(FXCollections.observableArrayList(nombres));
            } else {
                Resultado local = principal.getCatalogo().mostrarGeneros();
                if (local.isOk()) {
                    vista.getComboGenero().setItems(
                            FXCollections.observableArrayList(local.<List<String>>getDato()));
                }
            }
        }));
    }

    private void mostrarFilas() {
        String genero = vista.getComboGenero().getValue();
        List<Pelicula> filas = genero == null || genero.isBlank()
                ? filasCompletas
                : filasCompletas.stream()
                        .filter(p -> p.getGenero() != null && p.getGenero().equalsIgnoreCase(genero))
                        .toList();
        vista.getTabla().setItems(FXCollections.observableArrayList(filas));
        vista.setSeccion(switch (modo) {
            case API_POPULARES -> "TODAS LAS PELÍCULAS";
            case API_CARTELERA -> "ESTRENOS";
            case API_PROXIMOS -> "PRÓXIMOS ESTRENOS";
            case API_BUSCAR -> "RESULTADOS DE LA BÚSQUEDA";
            case LOCAL_BUSCAR -> "RESULTADOS DE MI BASE";
            default -> "MI CARTELERA";
        });
        if (vista.getTabla().getSelectionModel().getSelectedItem() == null && !filas.isEmpty()) {
            vista.getTabla().getSelectionModel().selectFirst();
        }
    }

    private void actualizarPoster(Pelicula pelicula) {
        String url = pelicula == null ? null : AlmacenPosters.urlPoster(pelicula.getPosterPath());
        vista.setHero(pelicula);
        if (url == null) {
            vista.getPoster().setImage(null);
            return;
        }
        try {
            vista.getPoster().setImage(new Image(url, true));
        } catch (Exception e) {
            vista.getPoster().setImage(null);
        }
    }

    public VistaCartelera getVista() {
        return vista;
    }

    public void actualizar() {
        if (vista.getTabla().getItems().isEmpty() && !cargando) {
            cargando = true;
            cargarApi(Modo.API_CARTELERA, 1);
        }
    }

    /** Muestra el catalogo local ya importado despues de la importacion automatica. */
    public void recargar() {
        vista.getComboGenero().setValue(null);
        cargarLocal(0);
    }

    private int paginaActual() {
        return esModoApi() ? paginaApi : paginaLocal + 1;
    }

    private boolean esModoApi() {
        return modo == Modo.API_POPULARES || modo == Modo.API_CARTELERA
                || modo == Modo.API_PROXIMOS || modo == Modo.API_BUSCAR;
    }

    private void irPagina(int destino) {
        if (destino < 1) {
            return;
        }
        if (esModoApi()) {
            if (destino > paginasApi) {
                return;
            }
            cargarApi(modo, destino);
        } else {
            if (modo == Modo.LOCAL_BUSCAR) {
                return;
            }
            cargarLocal(destino - 1);
        }
    }

    private void cargarLocal(int pagina) {
        modo = Modo.LOCAL;
        Resultado r = principal.getCatalogo().cartelera(pagina);
        if (!r.isOk()) {
            mostrarError(r.getMensaje());
            return;
        }
        paginaLocal = Math.max(0, pagina);
        List<Pelicula> lista = r.getDato();
        apiActuales.clear();
        filasCompletas.clear();
        filasCompletas.addAll(lista);
        mostrarFilas();
        actualizarPaginas(paginaLocal + 1, principal.getCatalogo().totalPaginasCartelera(), r.getMensaje());
    }

    private void cargarApi(Modo modoNuevo, int pagina) {
        modo = modoNuevo;
        String texto = vista.getBusqueda().getText();
        java.util.concurrent.CompletableFuture<Resultado> futuro = switch (modoNuevo) {
            case API_POPULARES -> principal.getCatalogo().populares(pagina);
            case API_PROXIMOS -> principal.getCatalogo().proximos(pagina);
            case API_BUSCAR -> principal.getCatalogo().buscar(texto, pagina);
            default -> principal.getCatalogo().enCartelera(pagina);
        };
        vista.getMensaje().setText("Consultando la API de Cinemex...");
        futuro.thenAccept(r -> Platform.runLater(() -> {
            cargando = false;
            if (!r.isOk()) {
                mostrarError(r.getMensaje());
                if (modo == Modo.API_CARTELERA) {
                    cargarLocal(0);
                }
                return;
            }
            RespuestaApi<PeliculaApi> respuesta = r.getDato();
            List<PeliculaApi> resultados = respuesta.getResultados() == null
                    ? List.of() : respuesta.getResultados();
            List<Pelicula> filas = new ArrayList<>();
            apiActuales.clear();
            filasCompletas.clear();
            for (PeliculaApi t : resultados) {
                apiActuales.add(t);
                Pelicula fila = aPelicula(t);
                filas.add(fila);
                filasCompletas.add(fila);
            }
            paginaApi = Math.max(1, respuesta.getPage() == 0 ? pagina : respuesta.getPage());
            paginasApi = Math.max(1, respuesta.getPaginasTotales());
            mostrarFilas();
            String mensaje = resultados.isEmpty()
                    ? "La API no devolvio resultados para esta consulta."
                    : resultados.size() + " peliculas de la API (pagina " + paginaApi + ").";
            actualizarPaginas(paginaApi, paginasApi, mensaje);
        }));
    }

    private void actualizarPaginas(int pagina, int total, String mensaje) {
        vista.getLblPagina().setText("Pagina " + pagina + " de " + total);
        vista.getBtnAnterior().setDisable(pagina <= 1);
        vista.getBtnSiguiente().setDisable(pagina >= total);
        vista.getMensaje().setText(mensaje);
        principal.mensaje(mensaje);
    }

    private Pelicula aPelicula(PeliculaApi t) {
        Pelicula p = new Pelicula();
        p.setId(-t.getId());
        p.setIdApi(t.getId());
        p.setTitulo(t.getTitulo());
        p.setSinopsis(t.getSinopsis());
        p.setDuracion(t.getDuracion() > 0 ? t.getDuracion() : 90);
        p.setGenero(nombreGenero(t));
        p.setDirector(t.getDirector());
        p.setClasificacion(t.isAdulto() ? Clasificacion.D : Clasificacion.B);
        p.setEstatus(EstatusPelicula.EN_CARTELERA);
        p.setPosterPath(t.getPosterPath());
        return p;
    }

    private String nombreGenero(PeliculaApi t) {
        if (t.getGeneros() != null && !t.getGeneros().isEmpty() && t.getGeneros().get(0) != null) {
            String nombre = t.getGeneros().get(0).getNombre();
            if (nombre != null && !nombre.isBlank()) {
                return nombre;
            }
        }
        return "General";
    }

    private Pelicula seleccionada() {
        return vista.getTabla().getSelectionModel().getSelectedItem();
    }

    private PeliculaApi apiSeleccionada() {
        Pelicula fila = seleccionada();
        if (fila == null || fila.getIdApi() == null) {
            return null;
        }
        return apiActuales.stream()
                .filter(t -> t.getId() == fila.getIdApi())
                .findFirst()
                .orElse(null);
    }

    private void verDetalle() {
        if (esModoApi()) {
            PeliculaApi t = apiSeleccionada();
            if (t == null) {
                mostrarError("Selecciona una pelicula de la lista.");
                return;
            }
            vista.getMensaje().setText("Consultando detalle en la API...");
            principal.getCatalogo().detalle(t.getId()).thenAccept(r -> Platform.runLater(() -> {
                if (!r.isOk()) {
                    mostrarError(r.getMensaje());
                    return;
                }
                ControladorDetalle.mostrar(principal.getStage(), r.getDato(),
                        principal.getCatalogo(), principal);
            }));
        } else {
            Pelicula p = seleccionada();
            if (p == null) {
                mostrarError("Selecciona una pelicula de la lista.");
                return;
            }
            ControladorDetalle.mostrarLocal(principal.getStage(), p,
                    principal.getCatalogo(), principal);
        }
    }

    private void importarSeleccionada() {
        if (!principal.getAutenticacion().esAdministrador()) {
            mostrarError("Inicia sesion como administrador para importar peliculas.");
            return;
        }
        PeliculaApi t = apiSeleccionada();
        if (t == null) {
            mostrarError("Selecciona una pelicula de la API para importar.");
            return;
        }
        vista.getMensaje().setText("Consultando detalle en la API...");
        importarConDetalle(t).thenAccept(r -> Platform.runLater(() -> {
            Alert alerta = new Alert(r.isOk() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                    r.getMensaje(), ButtonType.OK);
            Estilos.dialogo(alerta.getDialogPane());
            alerta.showAndWait();
            if (r.isOk()) {
                cargarLocal(paginaLocal);
                principal.actualizarFunciones();
            }
        }));
    }

    /** El detalle trae genero, duracion y clasificacion reales; el listado no. */
    private CompletableFuture<Resultado> importarConDetalle(PeliculaApi t) {
        return principal.getCatalogo().detalle(t.getId()).thenCompose(r -> {
            if (!r.isOk()) {
                return CompletableFuture.completedFuture(r);
            }
            return CompletableFuture.completedFuture(principal.getCatalogo().importarDeApi(r.getDato()));
        });
    }

    private void verHorarios() {
        Pelicula p = seleccionada();
        if (p == null) {
            mostrarError("Selecciona una pelicula.");
            return;
        }
        if (p.getId() > 0) {
            principal.mostrarFunciones(p);
            return;
        }
        if (!principal.getAutenticacion().esAdministrador()) {
            mostrarError("Esa pelicula aun no esta en la cartelera local. Pide al administrador que la importe.");
            return;
        }
        PeliculaApi t = apiSeleccionada();
        if (t == null) {
            mostrarError("No se pudo identificar la pelicula de la API.");
            return;
        }
        importarConDetalle(t).thenAccept(r -> Platform.runLater(() -> {
            if (!r.isOk()) {
                mostrarError(r.getMensaje());
                return;
            }
            Pelicula importada = r.getDato();
            cargarLocal(0);
            principal.actualizarFunciones();
            principal.mostrarFunciones(importada);
        }));
    }

    private void mostrarError(String mensaje) {
        vista.getMensaje().setText(mensaje);
        principal.mensaje(mensaje);
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK);
        Estilos.dialogo(alerta.getDialogPane());
        alerta.showAndWait();
    }
}
