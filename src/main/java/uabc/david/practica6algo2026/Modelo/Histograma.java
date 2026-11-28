package uabc.david.practica6algo2026.Modelo;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Distribución de una columna numérica. Divide el rango entre el mínimo
 * y el máximo en barras y cuenta cuántos valores caen en cada una.
 */
public class Histograma {
    private final int barrasNormales = 20;
    private final int maximoBarrasEnteras = 30;
    private final double minimo;
    private final double maximo;
    private final boolean unaBarraPorEntero;
    private final int unicos;
    private final int[] conteos;

    public Histograma(ArrayList<Double> valores) {
        // Busca el mínimo, el máximo, los valores distintos y si todos son enteros.
        double menor = Double.POSITIVE_INFINITY;
        double mayor = Double.NEGATIVE_INFINITY;
        boolean todosEnteros = true;
        HashSet<Double> distintos = new HashSet<>();
        for (double valor : valores) {
            menor = Math.min(menor, valor);
            mayor = Math.max(mayor, valor);
            distintos.add(valor);
            if (valor != Math.rint(valor)) {
                todosEnteros = false;
            }
        }
        if (valores.isEmpty()) {
            menor = 0;
            mayor = 0;
        }
        minimo = menor;
        maximo = mayor;
        unicos = distintos.size();

        // Decide cuántas barras tendrá el histograma.
        unaBarraPorEntero = !valores.isEmpty() && todosEnteros && (maximo - minimo + 1) <= maximoBarrasEnteras;
        int barras;
        if (valores.isEmpty()) {
            barras = 0;
        } else if (unaBarraPorEntero) {
            barras = (int) (maximo - minimo) + 1;
        } else if (minimo == maximo) {
            barras = 1;
        } else {
            barras = barrasNormales;
        }

        // Cuenta cuántos valores caen en cada barra.
        conteos = new int[barras];
        for (double valor : valores) {
            conteos[indiceDeBarra(valor)]++;
        }
    }

    /**
     * Barra a la que pertenece un valor (el máximo entra en la última barra).
     */
    private int indiceDeBarra(double valor) {
        if (conteos.length == 1) {
            return 0;
        }
        int indice;
        if (unaBarraPorEntero) {
            indice = (int) (valor - minimo);
        } else {
            indice = (int) ((valor - minimo) / getAnchoBarra());
        }
        return Math.min(indice, conteos.length - 1);
    }

    private double getAnchoBarra() {
        if (unaBarraPorEntero) {
            return 1;
        }
        return (maximo - minimo) / conteos.length;
    }

    public boolean estaVacio() { return conteos.length == 0; }
    public int getCantidadBarras() { return conteos.length; }
    public int getConteo(int indice) { return conteos[indice]; }
    public double getMinimo() { return minimo; }
    public double getMaximo() { return maximo; }
    public int getUnicos() { return unicos; }

    public boolean isUnaBarraPorEntero() {
        return unaBarraPorEntero;
    }

    public double getInicioBarra(int indice) {
        return minimo + indice * getAnchoBarra();
    }

    public double getFinBarra(int indice) {
        if (unaBarraPorEntero) {
            return getInicioBarra(indice);
        }
        if (indice == conteos.length - 1) {
            return maximo;
        }
        return getInicioBarra(indice + 1);
    }
}
