package uabc.david.practica6algo2026.Vista.Resumen;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import uabc.david.practica6algo2026.Modelo.FrecuenciasTexto;
import uabc.david.practica6algo2026.Vista.FormatoTexto;

/**
 * Celda de la fila de resumen para columnas de texto que funcionan como identificador.
 * Muestra solo la cantidad de valores únicos. Si hubiera celdas vacías, se indica su porcentaje.
 */
public class CeldaValoresUnicos {
    private final VBox contenedor = new VBox(2);

    public CeldaValoresUnicos(FrecuenciasTexto frecuencias, FormatoTexto formato) {
        Label lblCantidad = new Label(String.valueOf(frecuencias.getUnicos()));
        lblCantidad.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #202124;");

        Label lblTexto = new Label("valores únicos");
        lblTexto.setStyle("-fx-font-size: 12px; -fx-font-weight: normal; -fx-text-fill: #5f6368;");

        contenedor.getChildren().addAll(lblCantidad, lblTexto);
        if (frecuencias.getNulos() > 0) {
            Label lblNulos = new Label("[null] " + formato.porcentaje(frecuencias.getNulos(), frecuencias.getTotal()));
            lblNulos.setStyle("-fx-font-size: 12px; -fx-font-weight: normal; -fx-text-fill: #d93025;");
            contenedor.getChildren().add(lblNulos);
        }
        contenedor.setAlignment(Pos.CENTER);
    }

    public Region getNodo() {
        return contenedor;
    }
}
