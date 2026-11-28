package uabc.david.practica6algo2026.Modelo;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Cuenta cuántas veces aparece cada valor de una columna de texto (o booleana) y conserva
 * los 10 más frecuentes, de mayor a menor. Las celdas vacías se cuentan aparte como nulos.
 */
public class FrecuenciasTexto {
    private final int valoresGuardados = 10;
    private final HashMap<String, Integer> vecesPorValor = new HashMap<>();
    private final ArrayList<String> masFrecuentes = new ArrayList<>();
    private final ArrayList<Integer> vecesMasFrecuentes = new ArrayList<>();
    private final int nulos;
    private final int total;

    /**
     * @param textos valores no vacíos de la columna.
     * @param nulos cantidad de celdas vacías.
     */
    public FrecuenciasTexto(ArrayList<String> textos, int nulos) {
        this.nulos = nulos;
        this.total = textos.size() + nulos;

        // Cuenta las apariciones de cada valor.
        for (String texto : textos) {
            if (vecesPorValor.containsKey(texto)) {
                vecesPorValor.put(texto, vecesPorValor.get(texto) + 1);
            } else {
                vecesPorValor.put(texto, 1);
            }
        }

        // Ordena los valores de más a menos frecuente (en empate, alfabéticamente).
        ArrayList<String> valores = new ArrayList<>(vecesPorValor.keySet());
        valores.sort((a, b) -> {
            int comparacion = Integer.compare(vecesPorValor.get(b), vecesPorValor.get(a));
            if (comparacion != 0) {
                return comparacion;
            }
            return a.compareTo(b);
        });
        for (int i = 0; i < valores.size() && i < valoresGuardados; i++) {
            masFrecuentes.add(valores.get(i));
            vecesMasFrecuentes.add(vecesPorValor.get(valores.get(i)));
        }
    }

    public int getTotal() {
        return total;
    }
    public int getNulos() {
        return nulos;
    }
    public int getUnicos() {
        return vecesPorValor.size();
    }

    public ArrayList<String> getMasFrecuentes() {
        return new ArrayList<>(masFrecuentes);
    }

    /**
     * Veces que aparece cada valor de getMasFrecuentes(), en el mismo orden.
     * */
    public ArrayList<Integer> getVecesMasFrecuentes() {
        return new ArrayList<>(vecesMasFrecuentes);
    }

    /**
     * Veces que aparece un valor, sin distinguir mayúsculas ("True" y "true" cuentan igual).
     * */
    public int getVecesSinImportarMayusculas(String buscado) {
        int suma = 0;
        for (String valor : vecesPorValor.keySet()) {
            if (valor.equalsIgnoreCase(buscado)) {
                suma += vecesPorValor.get(valor);
            }
        }
        return suma;
    }

    /**
     * true si la columna es prácticamente un identificador, ningún valor
     * (ni siquiera las celdas vacías) llega al 1 % de los registros).
     */
    public boolean esMayormenteUnica() {
        if (total == 0) {
            return false;
        }
        int masRepetido = nulos;
        if (!vecesMasFrecuentes.isEmpty() && vecesMasFrecuentes.get(0) > masRepetido) {
            masRepetido = vecesMasFrecuentes.get(0);
        }
        return masRepetido * 100 < total;
    }
}

