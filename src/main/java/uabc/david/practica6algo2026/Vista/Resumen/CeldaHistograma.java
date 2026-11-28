package uabc.david.practica6algo2026.Vista.Resumen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import uabc.david.practica6algo2026.Modelo.Histograma;
import uabc.david.practica6algo2026.Vista.FormatoTexto;

/**
 * Celda de la fila de resumen para columnas numéricas y de fecha.
 * Un histograma sin ejes visibles con el mínimo y el máximo debajo.
 */
public class CeldaHistograma {
    private final String estiloBarra = "-fx-bar-fill: #4285f4; -fx-background-insets: 0; -fx-padding: 0;";
    private final String estiloBarraResaltada = "-fx-bar-fill: #1a56c4; -fx-background-insets: 0; -fx-padding: 0;";
    private final String estiloRelleno = "-fx-bar-fill: transparent; -fx-background-insets: 0; -fx-padding: 0;";
    private final String estiloRellenoResaltado = "-fx-bar-fill: rgba(66, 133, 244, 0.15); -fx-background-insets: 0; -fx-padding: 0;";

    private final double alturaMinimaVisible = 0.03;

    private final Histograma histograma;
    private final boolean esFecha;
    private final FormatoTexto formato;
    private final VBox contenedor = new VBox(2);

    public CeldaHistograma(Histograma histograma, boolean esFecha, FormatoTexto formato) {
        this.histograma = histograma;
        this.esFecha = esFecha;
        this.formato = formato;
        if (histograma.estaVacio()) {
            Label sinDatos = new Label("Sin datos");
            sinDatos.setStyle("-fx-font-size: 11px; -fx-text-fill: #5f6368;");
            contenedor.getChildren().add(sinDatos);
            contenedor.setAlignment(Pos.CENTER);
        } else {
            StackedBarChart<String, Number> grafica = crearGrafica();
            VBox.setVgrow(grafica, Priority.ALWAYS);
            contenedor.getChildren().addAll(grafica, crearLimites());
        }
    }

    /**
     * Crea el histograma (una columna por intervalo, sin ejes, cuadrícula ni fondo).
     */
    private StackedBarChart<String, Number> crearGrafica() {
        CategoryAxis ejeX = new CategoryAxis();
        ejeX.setTickLabelsVisible(false);
        ejeX.setTickMarkVisible(false);
        ejeX.setTickLength(0);
        ejeX.setGapStartAndEnd(false);
        ejeX.setStyle("-fx-border-color: #dadce0 transparent transparent transparent;");

        NumberAxis ejeY = new NumberAxis();
        ejeY.setTickLabelsVisible(false);
        ejeY.setTickMarkVisible(false);
        ejeY.setMinorTickVisible(false);
        ejeY.setTickLength(0);
        ejeY.setForceZeroInRange(true);
        ejeY.setStyle("-fx-border-color: transparent;");
        ejeY.setMinWidth(0);
        ejeY.setPrefWidth(0);

        StackedBarChart<String, Number> grafica = new StackedBarChart<>(ejeX, ejeY);
        grafica.setAnimated(false);
        grafica.setLegendVisible(false);
        if (histograma.getCantidadBarras() > 6) {
            grafica.setCategoryGap(1);
        } else {
            grafica.setCategoryGap(4);
        }
        grafica.setHorizontalGridLinesVisible(false);
        grafica.setVerticalGridLinesVisible(false);
        grafica.setHorizontalZeroLineVisible(false);
        grafica.setVerticalZeroLineVisible(false);
        grafica.setAlternativeRowFillVisible(false);
        grafica.setAlternativeColumnFillVisible(false);
        grafica.setPadding(Insets.EMPTY);
        grafica.setMinSize(0, 0);
        grafica.setPrefSize(10, 10);
        Node fondo = grafica.lookup(".chart-plot-background");
        if (fondo != null) {
            fondo.setStyle("-fx-background-color: transparent;");
        }

        // La barra más alta define la altura de todas las franjas.
        int conteoMaximo = 0;
        for (int i = 0; i < histograma.getCantidadBarras(); i++) {
            conteoMaximo = Math.max(conteoMaximo, histograma.getConteo(i));
        }
        double alturaMinima = conteoMaximo * alturaMinimaVisible;

        XYChart.Series<String, Number> serieBarras = new XYChart.Series<>();
        XYChart.Series<String, Number> serieRelleno = new XYChart.Series<>();
        for (int i = 0; i < histograma.getCantidadBarras(); i++) {
            int conteo = histograma.getConteo(i);
            double alturaBarra = 0;
            if (conteo > 0) {
                alturaBarra = Math.max(conteo, alturaMinima);
            }
            String categoria = String.valueOf(i + 1);
            XYChart.Data<String, Number> barra = new XYChart.Data<>(categoria, alturaBarra);
            XYChart.Data<String, Number> relleno = new XYChart.Data<>(categoria, conteoMaximo - alturaBarra);
            serieBarras.getData().add(barra);
            serieRelleno.getData().add(relleno);
            prepararFranja(barra, relleno, textoTooltip(i));
        }
        grafica.getData().add(serieBarras);
        grafica.getData().add(serieRelleno);
        return grafica;
    }

    private void prepararFranja(XYChart.Data<String, Number> barra, XYChart.Data<String, Number> relleno,
                                String textoTooltip) {
        Tooltip tooltip = new Tooltip(textoTooltip);
        tooltip.setShowDelay(Duration.millis(100));

        barra.nodeProperty().addListener((observable, anterior, nodo) -> {
            if (nodo != null) {
                nodo.setStyle(estiloBarra);
                Tooltip.install(nodo, tooltip);
                nodo.setOnMouseEntered(evento -> resaltarFranja(barra, relleno, true));
                nodo.setOnMouseExited(evento -> resaltarFranja(barra, relleno, false));
            }
        });
        relleno.nodeProperty().addListener((observable, anterior, nodo) -> {
            if (nodo != null) {
                nodo.setStyle(estiloRelleno);
                Tooltip.install(nodo, tooltip);
                nodo.setOnMouseEntered(evento -> resaltarFranja(barra, relleno, true));
                nodo.setOnMouseExited(evento -> resaltarFranja(barra, relleno, false));
            }
        });
    }

    private void resaltarFranja(XYChart.Data<String, Number> barra, XYChart.Data<String, Number> relleno,
                                boolean activa) {
        if (barra.getNode() != null) {
            barra.getNode().setStyle(activa ? estiloBarraResaltada : estiloBarra);
        }
        if (relleno.getNode() != null) {
            relleno.getNode().setStyle(activa ? estiloRellenoResaltado : estiloRelleno);
        }
    }

    private String textoTooltip(int indice) {
        String rango;
        if (histograma.isUnaBarraPorEntero()) {
            rango = "Valor: " + formato.valorExacto(histograma.getInicioBarra(indice), esFecha);
        } else {
            boolean esUltima = indice == histograma.getCantidadBarras() - 1;
            String cierre = esUltima ? "]" : ")";
            rango = "[" + formato.valorExacto(histograma.getInicioBarra(indice), esFecha) + " – "
                    + formato.valorExacto(histograma.getFinBarra(indice), esFecha) + cierre;
        }
        return rango + "\n" + formato.registros(histograma.getConteo(indice));
    }

    /**
     * Mínimo a la izquierda y máximo a la derecha, debajo del histograma.
     */
    private HBox crearLimites() {
        Label lblMinimo = crearEtiqueta(formato.limiteHistograma(histograma.getMinimo(), esFecha));
        Label lblMaximo = crearEtiqueta(formato.limiteHistograma(histograma.getMaximo(), esFecha));
        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);
        return new HBox(lblMinimo, espaciador, lblMaximo);
    }

    private Label crearEtiqueta(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setStyle("-fx-font-size: 11px; -fx-font-weight: normal; -fx-text-fill: #5f6368;");
        return etiqueta;
    }

    public Region getNodo() {
        return contenedor;
    }
}
