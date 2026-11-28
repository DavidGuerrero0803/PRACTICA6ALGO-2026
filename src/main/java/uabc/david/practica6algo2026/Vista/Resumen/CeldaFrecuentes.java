package uabc.david.practica6algo2026.Vista.Resumen;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import uabc.david.practica6algo2026.Modelo.FrecuenciasTexto;
import uabc.david.practica6algo2026.Vista.FormatoTexto;

import java.util.ArrayList;

/**
 * Celda de la fila de resumen para columnas de texto con valores repetidos.
 * Muestra los 2 datos más frecuentes (contando null como un dato más) y el resto en "Other".
 */
public class CeldaFrecuentes {
    private final String colorNormal = "#202124";
    private final String colorNulo = "#d93025";
    private final String colorOtros = "#5f6368";
    private final int filasPrincipales = 2;

    private final FormatoTexto formato;
    private final int total;
    private final GridPane lista = new GridPane();
    private final VBox contenedor = new VBox();

    public CeldaFrecuentes(FrecuenciasTexto frecuencias, FormatoTexto formato) {
        this.formato = formato;
        this.total = frecuencias.getTotal();
        prepararLista();

        // Elige los 2 datos más frecuentes.
        ArrayList<String> valores = frecuencias.getMasFrecuentes();
        ArrayList<Integer> veces = frecuencias.getVecesMasFrecuentes();
        int nulos = frecuencias.getNulos();
        boolean nuloPendiente = nulos > 0;
        int siguienteValor = 0;
        int mostrados = 0;
        int fila = 0;

        while (fila < filasPrincipales) {
            boolean quedanValores = siguienteValor < valores.size();
            if (!quedanValores && !nuloPendiente) {
                break;
            }
            boolean tocaNulo = nuloPendiente && (!quedanValores || nulos >= veces.get(siguienteValor));
            if (tocaNulo) {
                agregarFila(fila, "[null]", nulos, colorNulo);
                mostrados += nulos;
                nuloPendiente = false;
            } else {
                agregarFila(fila, valores.get(siguienteValor), veces.get(siguienteValor), colorNormal);
                mostrados += veces.get(siguienteValor);
                siguienteValor++;
            }
            fila++;
        }

        // Lo que no se mostró se agrupa en "Other (n)".
        int otros = total - mostrados;
        if (otros > 0) {
            agregarFila(fila, "Other (" + otros + ")", otros, colorOtros);
        }

        contenedor.getChildren().add(lista);
        contenedor.setAlignment(Pos.CENTER_LEFT);
        contenedor.setMinWidth(0);
        contenedor.setMaxWidth(Double.MAX_VALUE);
    }

    private void prepararLista() {
        lista.setVgap(10);
        lista.setMinWidth(0);
        lista.setMaxWidth(Double.MAX_VALUE);
        ColumnConstraints columnaValor = new ColumnConstraints();
        columnaValor.setHgrow(Priority.ALWAYS);
        columnaValor.setMinWidth(0);
        ColumnConstraints columnaPorcentaje = new ColumnConstraints();
        columnaPorcentaje.setMinWidth(Region.USE_PREF_SIZE);
        lista.getColumnConstraints().add(columnaValor);
        lista.getColumnConstraints().add(columnaPorcentaje);
    }

    private void agregarFila(int fila, String valor, int cantidad, String color) {
        Label lblValor = new Label(valor.replace('\n', ' '));
        lblValor.setTextOverrun(OverrunStyle.ELLIPSIS);
        lblValor.setMinWidth(0);
        lblValor.setMaxWidth(Double.MAX_VALUE);
        lblValor.setStyle("-fx-font-size: 12px; -fx-font-weight: normal; -fx-text-fill: " + color + ";");

        String textoTooltip = valor;
        if (textoTooltip.length() > 300) {
            textoTooltip = textoTooltip.substring(0, 300) + "…";
        }
        Tooltip tooltip = new Tooltip(textoTooltip + "\n" + formato.registrosConPorcentaje(cantidad, total));
        tooltip.setShowDelay(Duration.millis(100));
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(380);
        lblValor.setTooltip(tooltip);

        Label lblPorcentaje = new Label(formato.porcentaje(cantidad, total));
        lblPorcentaje.setStyle("-fx-font-size: 12px; -fx-font-weight: normal; -fx-padding: 0 0 0 8; -fx-text-fill: "
                + color + ";");

        lista.add(lblValor, 0, fila);
        lista.add(lblPorcentaje, 1, fila);
    }

    public Region getNodo() {
        return contenedor;
    }
}
