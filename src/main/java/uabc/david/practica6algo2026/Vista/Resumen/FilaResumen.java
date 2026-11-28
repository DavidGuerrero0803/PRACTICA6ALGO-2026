package uabc.david.practica6algo2026.Vista.Resumen;

import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import uabc.david.practica6algo2026.Modelo.ResumenColumna;
import uabc.david.practica6algo2026.Vista.FormatoTexto;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Fila de gráficas que aparece debajo de los encabezados de la tabla.
 */
public class FilaResumen {
    private final double altoCelda = 160;
    private final FormatoTexto formato = new FormatoTexto();
    private final HashMap<String, Node> celdaPorColumna = new HashMap<>();

    /**
     * Crea la celda de cada columna.
     * @param resumenes resumen calculado por el modelo para cada columna.
     * @param anchoColumnas ancho de cada columna de la tabla, para que la celda lo siga.
     */
    public void construir(ArrayList<ResumenColumna> resumenes, HashMap<String, ReadOnlyDoubleProperty> anchoColumnas) {
        celdaPorColumna.clear();
        for (ResumenColumna resumen : resumenes) {
            Region contenido = crearContenido(resumen);
            VBox celda = envolverEnCelda(contenido, anchoColumnas.get(resumen.getColumna()));
            celdaPorColumna.put(resumen.getColumna(), celda);
        }
    }

    /**
     * Elige el tipo de celda según el tipo de dato de la columna.
     */
    private Region crearContenido(ResumenColumna resumen) {
        if (resumen.esNumerica() || resumen.esFecha()) {
            return new CeldaHistograma(resumen.getHistograma(), resumen.esFecha(), formato).getNodo();
        }
        if (resumen.esBooleana()) {
            return new CeldaPastel(resumen.getFrecuencias(), formato).getNodo();
        }
        if (resumen.getFrecuencias().esMayormenteUnica()) {
            return new CeldaValoresUnicos(resumen.getFrecuencias(), formato).getNodo();
        }
        return new CeldaFrecuentes(resumen.getFrecuencias(), formato).getNodo();
    }

    /**
     * Contenedor de alto fijo cuyo ancho sigue al de la columna (menos un pequeño margen).
     */
    private VBox envolverEnCelda(Region contenido, ReadOnlyDoubleProperty anchoColumna) {
        VBox celda = new VBox(contenido);
        celda.setPadding(new Insets(6, 4, 6, 4));
        celda.setMinSize(0, altoCelda);
        celda.setPrefHeight(altoCelda);
        celda.setMaxHeight(altoCelda);
        VBox.setVgrow(contenido, Priority.ALWAYS);
        if (anchoColumna != null) {
            celda.prefWidthProperty().bind(anchoColumna.subtract(14));
            celda.maxWidthProperty().bind(celda.prefWidthProperty());
        }
        return celda;
    }

    public boolean estaVacia() {
        return celdaPorColumna.isEmpty();
    }

    /**
     * Celda de la columna indicada (o null si no hay resumen para ella).
     */
    public Node getNodo(String columna) {
        return celdaPorColumna.get(columna);
    }

}
