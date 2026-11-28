package uabc.david.practica6algo2026;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import uabc.david.practica6algo2026.Controlador.ControladorOrdenamientos;
import uabc.david.practica6algo2026.Modelo.LectorCSV;
import uabc.david.practica6algo2026.Vista.VentanaGraficaTiempos;
import uabc.david.practica6algo2026.Vista.VistaPrincipal;

/**
 * Punto de entrada de la aplicación.
 */
public class OrdenamientosGUI extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage escenario) {
        LectorCSV lector = new LectorCSV("/datos_musica.csv");
        VistaPrincipal vista = new VistaPrincipal();
        VentanaGraficaTiempos ventanaGrafica = new VentanaGraficaTiempos(escenario);
        ControladorOrdenamientos controlador = new ControladorOrdenamientos(lector, vista, ventanaGrafica);

        escenario.setTitle("Ordenamientos");
        escenario.setScene(new Scene(vista.getRaiz(), 1400, 760));
        escenario.setMinWidth(1000);
        escenario.setMinHeight(640);
        escenario.setOnCloseRequest(evento -> Platform.exit());
        escenario.show();

        controlador.iniciar();
    }
}
