package uabc.david.practica6algo2026.Vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.converter.NumberStringConverter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

/**
 * Ventana secundaria con un BarChart que compara en milisegundos
 * los tiempos de los algoritmos sobre la columna evaluada.
 */
public class VentanaGraficaTiempos {
    private final Stage ventana = new Stage();
    private final ArrayList<String> algoritmos = new ArrayList<>();
    private final String[] colores = {"#20beff", "#ff7043", "#ab47bc", "#66bb6a", "#ffca28", "#5c6bc0"};
    private final FormatoTexto formato = new FormatoTexto();

    private final double anchoMaximoBarra = 140;
    private final double separacionMinima = 30;

    private final CategoryAxis ejeX = new CategoryAxis();
    private final NumberAxis ejeY = new NumberAxis();
    private final BarChart<String, Number> grafica = new BarChart<>(ejeX, ejeY);
    private final FlowPane leyenda = new FlowPane(28, 12);

    private final HashMap<String, Double> tiempos = new HashMap<>();
    private String columnaActual;

    public VentanaGraficaTiempos(Stage propietario) {
        ventana.initOwner(propietario);
        ventana.setTitle("Gráfica comparativa de tiempos de ordenamiento");
        construir();
    }

    /**
     * Define los algoritmos (y su orden) que se graficarán,
     * cada uno conserva siempre su color.
     */
    public void setAlgoritmos(ArrayList<String> nombres) {
        algoritmos.clear();
        algoritmos.addAll(nombres);
    }

    private void construir() {
        ejeX.setLabel("Algoritmo de ordenamiento");
        ejeY.setLabel("Tiempo de ejecución (milisegundos)");
        ejeY.setForceZeroInRange(true);
        ejeY.setTickLabelFormatter(new NumberStringConverter(Locale.US, "#,##0.###"));
        grafica.setAnimated(false);
        grafica.setLegendVisible(false); // se usa la leyenda propia con colores y tiempos
        grafica.setCategoryGap(separacionMinima);
        grafica.setTitle("Tiempos de ordenamiento");
        ejeX.widthProperty().addListener((observable, anterior, nuevo) -> ajustarAnchoBarras());
        VBox.setVgrow(grafica, Priority.ALWAYS);

        leyenda.setAlignment(Pos.CENTER);
        leyenda.setPadding(new Insets(12));
        leyenda.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8;");

        VBox raiz = new VBox(10, grafica, leyenda);
        raiz.setPadding(new Insets(16));
        raiz.setStyle("-fx-background-color: white;");
        ventana.setScene(new Scene(raiz, 980, 620));
        actualizar();
    }

    /**
     * Reemplaza lo graficado con los tiempos (en ms) de la última ejecución.
     */
    public void registrarResultados(String columna, HashMap<String, Double> nuevosTiempos) {
        tiempos.clear();
        tiempos.putAll(nuevosTiempos);
        columnaActual = columna;
        actualizar();
    }

    /**
     * Abre la ventana (o la trae al frente si ya está abierta).
     */
    public void mostrar() {
        if (!ventana.isShowing()) {
            ventana.show();
        }
        ventana.toFront();
    }

    /**
     * Vuelve a dibujar las barras y la leyenda con los tiempos guardados.
     */
    private void actualizar() {
        grafica.getData().clear();
        leyenda.getChildren().clear();

        if (tiempos.isEmpty()) {
            grafica.setTitle("Tiempos de ordenamiento");
            Label vacio = new Label("Aún no se ha ejecutado ningún ordenamiento.");
            vacio.setStyle("-fx-text-fill: #9aa0a6;");
            leyenda.getChildren().add(vacio);
            return;
        }
        grafica.setTitle("Tiempos de ordenamiento - columna \"" + columnaActual + "\"");

        // Se recorren los algoritmos en su orden fijo; solo se dibujan los que tienen tiempo.
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (int i = 0; i < algoritmos.size(); i++) {
            String algoritmo = algoritmos.get(i);
            if (tiempos.containsKey(algoritmo)) {
                double milisegundos = tiempos.get(algoritmo);
                String color = colores[i % colores.length];

                XYChart.Data<String, Number> barra = new XYChart.Data<>(algoritmo, milisegundos);
                serie.getData().add(barra);
                colorear(barra, color);
                leyenda.getChildren().add(crearElementoLeyenda(algoritmo, milisegundos, color));
            }
        }
        grafica.getData().add(serie);
        ajustarAnchoBarras();
    }

    /**
     * Cada barra ocupa el espacio de su categoría menos la separación (categoryGap). Para que
     * ninguna barra pase de anchoMaximoBarra, la separación crece cuando hay pocas barras.
     */
    private void ajustarAnchoBarras() {
        int barras = 0;
        if (!grafica.getData().isEmpty()) {
            barras = grafica.getData().get(0).getData().size();
        }
        if (barras == 0 || ejeX.getWidth() <= 0) {
            return;
        }
        double anchoPorCategoria = ejeX.getWidth() / barras;
        grafica.setCategoryGap(Math.max(separacionMinima, anchoPorCategoria - anchoMaximoBarra));
    }

    /**
     * Elemento de la leyenda: cuadro de color, nombre de la función y su tiempo en ms.
     */
    private HBox crearElementoLeyenda(String algoritmo, double milisegundos, String color) {
        Region cuadro = new Region();
        cuadro.setMinSize(16, 16);
        cuadro.setMaxSize(16, 16);
        cuadro.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");

        Label nombre = new Label(algoritmo);
        nombre.setStyle("-fx-font-weight: bold; -fx-text-fill: #202124;");
        Label tiempo = new Label(formato.milisegundos(milisegundos));
        tiempo.setStyle("-fx-text-fill: #5f6368;");

        HBox elemento = new HBox(8, cuadro, new VBox(2, nombre, tiempo));
        elemento.setAlignment(Pos.CENTER_LEFT);
        return elemento;
    }

    /**
     * Crea el dibujo de la barra cuando la serie se agrega a la
     * gráfica, así que se espera a que exista para aplicarle el color.
     */
    private void colorear(XYChart.Data<String, Number> barra, String color) {
        String estilo = "-fx-bar-fill: " + color + ";";
        barra.nodeProperty().addListener((observable, anterior, nuevo) -> {
            if (nuevo != null) {
                nuevo.setStyle(estilo);
            }
        });
    }
}
