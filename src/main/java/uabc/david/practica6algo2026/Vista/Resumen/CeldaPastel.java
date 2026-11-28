package uabc.david.practica6algo2026.Vista.Resumen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import uabc.david.practica6algo2026.Modelo.FrecuenciasTexto;
import uabc.david.practica6algo2026.Vista.FormatoTexto;

/**
 * Celda de la fila de resumen para la columna booleana "spotify_track_explicit".
 */
public class CeldaPastel {
    private final String colorTrue = "#8ab4f8";
    private final String colorFalse = "#1a73e8";
    private final String colorNulo = "#174ea6";
    private final String colorTextoNulo = "#d93025";
    private final double tamanoPastel = 84;

    private final FormatoTexto formato;
    private final int total;
    private final PieChart pastel = new PieChart();
    private final VBox leyenda = new VBox(3);
    private final HBox contenedor;

    public CeldaPastel(FrecuenciasTexto frecuencias, FormatoTexto formato) {
        this.formato = formato;
        this.total = frecuencias.getTotal();

        pastel.setAnimated(false);
        pastel.setLegendVisible(false);
        pastel.setLabelsVisible(false);
        pastel.setStartAngle(90);
        pastel.setPadding(Insets.EMPTY);
        pastel.setMinSize(tamanoPastel, tamanoPastel);
        pastel.setPrefSize(tamanoPastel, tamanoPastel);
        pastel.setMaxSize(tamanoPastel, tamanoPastel);
        leyenda.setAlignment(Pos.CENTER_LEFT);

        agregarRebanada("true", frecuencias.getVecesSinImportarMayusculas("true"), colorTrue, false);
        agregarRebanada("false", frecuencias.getVecesSinImportarMayusculas("false"), colorFalse, false);
        agregarRebanada("[null]", frecuencias.getNulos(), colorNulo, true);

        contenedor = new HBox(8, pastel, leyenda);
        contenedor.setAlignment(Pos.CENTER_LEFT);
    }

    /**
     * Agrega una rebanada al pastel y su elemento correspondiente a la leyenda.
     */
    private void agregarRebanada(String nombre, int cantidad, String color, boolean esNulo) {
        if (cantidad <= 0) {
            return;
        }
        String textoTooltip = nombre + "\n" + formato.registrosConPorcentaje(cantidad, total);

        // Trozo del pastel (el PieChart crea su Node en cuanto se agrega el dato).
        PieChart.Data rebanada = new PieChart.Data(nombre, cantidad);
        pastel.getData().add(rebanada);
        if (rebanada.getNode() != null) {
            rebanada.getNode().setStyle("-fx-pie-color: " + color + "; -fx-border-color: white; -fx-border-width: 1;");
            Tooltip.install(rebanada.getNode(), crearTooltip(textoTooltip));
        }

        // Elemento de la leyenda (cuadro de color + nombre, y debajo cantidad y porcentaje).
        Region muestraColor = new Region();
        muestraColor.setMinSize(10, 10);
        muestraColor.setMaxSize(10, 10);
        muestraColor.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 2;");

        String colorNombre = esNulo ? colorTextoNulo : "#202124";
        Label lblNombre = new Label(nombre);
        lblNombre.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + colorNombre + ";");
        Label lblDatos = new Label(formato.conteoCompacto(cantidad) + "   " + formato.porcentaje(cantidad, total));
        lblDatos.setStyle("-fx-font-size: 11px; -fx-font-weight: normal; -fx-text-fill: #5f6368;");

        HBox titulo = new HBox(5, muestraColor, lblNombre);
        titulo.setAlignment(Pos.CENTER_LEFT);
        VBox elemento = new VBox(0, titulo, lblDatos);
        Tooltip.install(elemento, crearTooltip(textoTooltip));
        leyenda.getChildren().add(elemento);
    }

    private Tooltip crearTooltip(String texto) {
        Tooltip tooltip = new Tooltip(texto);
        tooltip.setShowDelay(Duration.millis(100));
        return tooltip;
    }

    public Region getNodo() {
        return contenedor;
    }
}
