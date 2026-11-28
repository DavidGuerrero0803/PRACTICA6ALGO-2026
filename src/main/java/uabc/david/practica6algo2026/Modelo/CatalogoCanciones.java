package uabc.david.practica6algo2026.Modelo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Guarda el dataset completo en su orden original y ofrece las operaciones sobre él.
 * Extrae los valores de una columna como arreglo (lo que reciben los algoritmos)
 */
public class CatalogoCanciones {
    private final ArrayList<Cancion> cancionesOriginales = new ArrayList<>();
    private final ArrayList<String> columnas = new ArrayList<>();

    /**
     * Lee el CSV y reemplaza el contenido del catálogo.
     */
    public void cargar(LectorCSV lector) throws IOException {
        ArrayList<Cancion> leidas = lector.leer();
        cancionesOriginales.clear();
        cancionesOriginales.addAll(leidas);
        columnas.clear();
        columnas.addAll(lector.getEncabezados());
    }

    /**
     * Copia de las canciones en el orden original del dataset.
     */
    public ArrayList<Cancion> getCanciones() {
        return new ArrayList<>(cancionesOriginales);
    }

    /**
     * Nombres de las 33 columnas, en el orden del archivo.
     */
    public ArrayList<String> getColumnas() {
        return new ArrayList<>(columnas);
    }

    public int getCantidad() {
        return cancionesOriginales.size();
    }

    public boolean estaVacio() {
        return cancionesOriginales.isEmpty();
    }

    /**
     * Una canción cualquiera, útil para preguntar el tipo de una columna.
     */
    public Cancion getMuestra() {
        return cancionesOriginales.get(0);
    }

    public boolean esColumnaNumerica(String columna) {
        return !estaVacio() && getMuestra().esNumerica(columna);
    }

    /**
     * Valores de una columna numérica en el orden original del dataset (null = celda vacía).
     */
    public Double[] extraerColumnaNumerica(String columna) {
        Double[] arreglo = new Double[cancionesOriginales.size()];
        for (int i = 0; i < arreglo.length; i++) {
            arreglo[i] = cancionesOriginales.get(i).getValorNumerico(columna);
        }
        return arreglo;
    }

    /**
     * Valores de una columna de texto en el orden original del dataset (null = celda vacía).
     */
    public String[] extraerColumnaTexto(String columna) {
        String[] arreglo = new String[cancionesOriginales.size()];
        for (int i = 0; i < arreglo.length; i++) {
            arreglo[i] = cancionesOriginales.get(i).getValorTexto(columna);
        }
        return arreglo;
    }

    /**
     * Acomoda las canciones en el mismo orden que el arreglo ordenado por el algoritmo.
     * @param valoresOriginales arreglo de la columna en el orden original (el que se extrajo).
     * @param valoresOrdenados el mismo arreglo después de ordenarlo.
     */
    public <T> ArrayList<Cancion> reordenarSegun(T[] valoresOriginales, T[] valoresOrdenados) {
        // Agrupa las canciones por su valor, respetando el orden original dentro de cada grupo.
        HashMap<T, ArrayList<Cancion>> cancionesPorValor = new HashMap<>();
        for (int i = 0; i < valoresOriginales.length; i++) {
            T valor = valoresOriginales[i];
            if (!cancionesPorValor.containsKey(valor)) {
                cancionesPorValor.put(valor, new ArrayList<>());
            }
            cancionesPorValor.get(valor).add(cancionesOriginales.get(i));
        }

        // Recorre los valores ya ordenados y para cada uno tomar la siguiente canción de su grupo.
        HashMap<T, Integer> siguientePorValor = new HashMap<>();
        ArrayList<Cancion> resultado = new ArrayList<>();
        for (T valor : valoresOrdenados) {
            int posicion = 0;
            if (siguientePorValor.containsKey(valor)) {
                posicion = siguientePorValor.get(valor);
            }
            resultado.add(cancionesPorValor.get(valor).get(posicion));
            siguientePorValor.put(valor, posicion + 1);
        }
        return resultado;
    }
}
