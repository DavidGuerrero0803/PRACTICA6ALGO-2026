package uabc.david.practica6algo2026.Modelo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Resumen de una columna para la fila de gráficas de la tabla.
 * Detecta el tipo de dato y guarda la distribución que le corresponde
 */
public class ResumenColumna {
    private final String tipoNumerica = "numerica";
    private final String tipoFecha = "fecha";
    private final String tipoBooleana = "booleana";
    private final String tipoTexto = "texto";

    private final String columna;
    private final String tipo;
    private final int total;
    private final int nulos;
    private final Histograma histograma;
    private final FrecuenciasTexto frecuencias;

    public ResumenColumna(String columna, ArrayList<Cancion> canciones) {
        this.columna = columna;
        this.total = canciones.size();
        boolean numerica = !canciones.isEmpty() && canciones.get(0).esNumerica(columna);

        // Separa los valores no vacíos y contar las celdas vacías.
        ArrayList<Double> numeros = new ArrayList<>();
        ArrayList<String> textos = new ArrayList<>();
        int vacias = 0;
        for (Cancion cancion : canciones) {
            if (cancion.esVacia(columna)) {
                vacias++;
            } else if (numerica) {
                numeros.add(cancion.getValorNumerico(columna));
            } else {
                textos.add(cancion.getValorTexto(columna));
            }
        }
        this.nulos = vacias;

        // Detecta el tipo y calcula la distribución que le corresponde.
        if (numerica) {
            tipo = tipoNumerica;
            histograma = new Histograma(numeros);
            frecuencias = null;
        } else if (sonBooleanos(textos)) {
            tipo = tipoBooleana;
            histograma = null;
            frecuencias = new FrecuenciasTexto(textos, nulos);
        } else if (sonFechas(textos)) {
            tipo = tipoFecha;
            histograma = new Histograma(convertirFechasADias(textos));
            frecuencias = null;
        } else {
            tipo = tipoTexto;
            histograma = null;
            frecuencias = new FrecuenciasTexto(textos, nulos);
        }
    }

    /**
     * true si todos los valores son "true" o "false" (sin importar mayúsculas).
     */
    private boolean sonBooleanos(ArrayList<String> textos) {
        if (textos.isEmpty()) {
            return false;
        }
        for (String texto : textos) {
            if (!texto.equalsIgnoreCase("true") && !texto.equalsIgnoreCase("false")) {
                return false;
            }
        }
        return true;
    }

    /**
     * true si todos los valores son fechas con formato yyyy-MM-dd.
     */
    private boolean sonFechas(ArrayList<String> textos) {
        if (textos.isEmpty()) {
            return false;
        }
        for (String texto : textos) {
            if (texto.length() != 10) {
                return false;
            }
            try {
                LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                return false;
            }
        }
        return true;
    }

    /**
     * Cada fecha se convierte en su número de día (días desde 1970-01-01) para graficarla.
     */
    private ArrayList<Double> convertirFechasADias(ArrayList<String> textos) {
        ArrayList<Double> dias = new ArrayList<>();
        for (String texto : textos) {
            dias.add((double) LocalDate.parse(texto).toEpochDay());
        }
        return dias;
    }

    public String getColumna() { return columna; }
    public int getTotal() { return total; }
    public int getNulos() { return nulos; }

    public boolean esNumerica() { return tipo.equals(tipoNumerica); }
    public boolean esFecha() { return tipo.equals(tipoFecha); }
    public boolean esBooleana() { return tipo.equals(tipoBooleana); }
    public boolean esTexto() { return tipo.equals(tipoTexto); }

    /**
     * Histograma de la columna (solo si es numérica o de fecha).
     */
    public Histograma getHistograma() {
        return histograma;
    }

    /**
     * Frecuencias de la columna (solo si es booleana o de texto).
     */
    public FrecuenciasTexto getFrecuencias() {
        return frecuencias; }
}
