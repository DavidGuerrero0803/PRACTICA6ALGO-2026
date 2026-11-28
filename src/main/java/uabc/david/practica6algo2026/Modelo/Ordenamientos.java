package uabc.david.practica6algo2026.Modelo;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Métodos de ordenamiento vistos en clase.
 */
public class Ordenamientos<T extends Comparable<T>> {
    private final Comparator<T> comparador = Comparator.nullsLast(Comparator.naturalOrder());

    public void seleccion(T[] a, int n) {
        for (int i = 0; i < n - 1; i++) {
            T menor = a[i];
            int k = i;

            for (int j = i + 1; j < n; j++) {
                if (comparador.compare(a[j], menor) < 0) {
                    menor = a[j];
                    k = j;
                }
            }
            a[k] = a[i];
            a[i] = menor;
        }
    }

    public void shell(T[] a, int n) {
        int inter = n + 1;

        while (inter > 1) {
            inter = inter / 2;
            int bandera = 1;

            while (bandera == 1) {
                bandera = 0;
                int i = 0;

                while ((i + inter) < n) {
                    if (comparador.compare(a[i], a[i + inter]) > 0) {
                        T aux = a[i];
                        a[i] = a[i + inter];
                        a[i + inter] = aux;
                        bandera = 1;
                    }
                    i = i + 1;
                }
            }
        }
    }

    public void quicksort(T[] a, int n) {
        recursivo(a, 0, n - 1);
    }

    private void recursivo(T[] a, int inicio, int fin) {
        int izq = inicio;
        int der = fin;
        int pos = inicio;
        boolean bandera = true;

        while (bandera) {
            bandera = false;

            while (comparador.compare(a[pos], a[der]) <= 0 && pos != der) {
                der = der - 1;
            }

            if (pos != der) {
                T aux = a[pos];
                a[pos] = a[der];
                a[der] = aux;
                pos = der;

                while (comparador.compare(a[pos], a[izq]) >= 0 && pos != izq) {
                    izq = izq + 1;
                }

                if (pos != izq) {
                    bandera = true;
                    aux = a[pos];
                    a[pos] = a[izq];
                    a[izq] = aux;
                    pos = izq;
                }
            }
        }

        if ((pos - 1) > inicio) {
            recursivo(a, inicio, pos - 1);
        }

        if (fin > (pos + 1)) {
            recursivo(a, pos + 1, fin);
        }
    }

    public void mergesort(T[] a, int n) {
        if (n > 1) {
            mergesortRecursivo(a, 0, n - 1);
        }
    }

    private void mergesortRecursivo(T[] a, int inicio, int fin) {
        if (inicio < fin) {
            int medio = (inicio + fin) / 2;

            mergesortRecursivo(a, inicio, medio);
            mergesortRecursivo(a, medio + 1, fin);

            mezclar(a, inicio, medio, fin);
        }
    }

    private void mezclar(T[] a, int inicio, int medio, int fin) {
        T[] izq = Arrays.copyOfRange(a, inicio, medio + 1);
        T[] der = Arrays.copyOfRange(a, medio + 1, fin + 1);

        int i = 0;
        int j = 0;
        int k = inicio;

        while (i < izq.length && j < der.length) {
            if (comparador.compare(izq[i], der[j]) <= 0) {
                a[k] = izq[i];
                i++;
            } else {
                a[k] = der[j];
                j++;
            }
            k++;
        }

        while (i < izq.length) {
            a[k] = izq[i];
            i++;
            k++;
        }

        while (j < der.length) {
            a[k] = der[j];
            j++;
            k++;
        }
    }

    public Comparator<T> getComparador() {
        return comparador;
    }
}
