package cinemex;

import cinemex.controladores.ControladorPrincipal;
import cinemex.servicios.ServicioAutenticacion;
import cinemex.servicios.ServicioCatalogo;
import cinemex.servicios.ServicioCompra;
import javafx.application.Application;
import javafx.stage.Stage;

/** Punto de entrada de la aplicacion de escritorio. */
public class Main extends Application {
    @Override
    public void start(Stage stage) {
        ServicioAutenticacion autenticacion = new ServicioAutenticacion();
        ServicioCatalogo catalogo = new ServicioCatalogo(autenticacion);
        ServicioCompra compras = new ServicioCompra(autenticacion);
        new ControladorPrincipal(stage, autenticacion, catalogo, compras).iniciar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
