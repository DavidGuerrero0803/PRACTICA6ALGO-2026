package uabc.david.practica6algo2026.Modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Ejecuta los 6 métodos de ordenamiento que se comparan y mide cuánto tarda cada uno.
 */
public class CronometroOrdenamiento<T extends Comparable<T>> {
    private final String metodoQuicksort = "Quicksort";
    private final String metodoShell = "Shell";
    private final String metodoSeleccion = "Selección directa";
    private final String metodoMergesort = "Mergesort";
    private final String metodoArraysSort = "Arrays.sort()";
    private final String metodoParallelSort = "Arrays.parallelSort()";
    private final Ordenamientos<T> ordenamientos = new Ordenamientos<>();

    /**
     * Los 6 métodos en el orden en que se muestran en la GUI.
     */
    public ArrayList<String> getNombresMetodos() {
        ArrayList<String> nombres = new ArrayList<>();
        nombres.add(metodoQuicksort);
        nombres.add(metodoShell);
        nombres.add(metodoSeleccion);
        nombres.add(metodoMergesort);
        nombres.add(metodoArraysSort);
        nombres.add(metodoParallelSort);
        return nombres;
    }

    /**
     * Ordena el arreglo (en el mismo arreglo) con la función indicada
     * y devuelve el tiempo en milisegundos.
     */
    public double medirMilisegundos(String metodo, T[] arreglo) {
        Comparator<T> comparador = ordenamientos.getComparador();
        long inicio;
        long fin;
        switch (metodo) {
            case metodoQuicksort:
                inicio = System.nanoTime();
                ordenamientos.quicksort(arreglo, arreglo.length);
                fin = System.nanoTime();
                break;
            case metodoShell:
                inicio = System.nanoTime();
                ordenamientos.shell(arreglo, arreglo.length);
                fin = System.nanoTime();
                break;
            case metodoSeleccion:
                inicio = System.nanoTime();
                ordenamientos.seleccion(arreglo, arreglo.length);
                fin = System.nanoTime();
                break;
            case metodoMergesort:
                inicio = System.nanoTime();
                ordenamientos.mergesort(arreglo, arreglo.length);
                fin = System.nanoTime();
                break;
            case metodoArraysSort:
                inicio = System.nanoTime();
                Arrays.sort(arreglo, comparador);
                fin = System.nanoTime();
                break;
            case metodoParallelSort:
                inicio = System.nanoTime();
                Arrays.parallelSort(arreglo, comparador);
                fin = System.nanoTime();
                break;
            default:
                throw new IllegalArgumentException("Método desconocido: " + metodo);
        }
        long nanosegundos = fin - inicio;
        return nanosegundos / 1_000_000.0;
    }

    /**
     * Comprueba que cada elemento sea menor o igual que el siguiente.
     */
    public boolean estaOrdenado(T[] arreglo) {
        Comparator<T> comparador = ordenamientos.getComparador();
        for (int i = 1; i < arreglo.length; i++) {
            if (comparador.compare(arreglo[i - 1], arreglo[i]) > 0) {
                return false;
            }
        }
        return true;
    }
}
