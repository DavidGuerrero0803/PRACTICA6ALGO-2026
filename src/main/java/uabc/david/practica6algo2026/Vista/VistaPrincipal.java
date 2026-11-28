package uabc.david.practica6algo2026.Vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Esta clase une el panel de controles (izquierda) y la tabla de datos (derecha).
 */
public class VistaPrincipal {

    private final BorderPane raiz = new BorderPane();
    private final PanelControles panelControles = new PanelControles();
    private final TablaCanciones tablaCanciones = new TablaCanciones();
    private final Label lblResumen = new Label("");

    public VistaPrincipal() {
        raiz.setLeft(panelControles.getNodo());
        raiz.setCenter(crearAreaDatos());
    }

    private VBox crearAreaDatos() {
        Label lblTitulo = new Label("Datos del dataset");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #202124;");
        lblResumen.setStyle("-fx-text-fill: #5f6368; -fx-font-size: 13px;");
        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);
        HBox encabezado = new HBox(12, lblTitulo, espaciador, lblResumen);
        encabezado.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(tablaCanciones.getNodo(), Priority.ALWAYS);
        VBox area = new VBox(12, encabezado, tablaCanciones.getNodo());
        area.setPadding(new Insets(16));
        area.setStyle("-fx-background-color: #f3f5f7;");
        return area;
    }

    /**
     * Nodo raíz para colocarlo en la escena.
     */
    public Parent getRaiz() {
        return raiz;
    }

    public PanelControles getPanelControles() {
        return panelControles;
    }

    public TablaCanciones getTablaCanciones() {
        return tablaCanciones;
    }

    /**
     * Texto de la esquina superior derecha.
     */
    public void setResumen(String texto) {
        lblResumen.setText(texto);
    }

    public void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.show();
    }
}
