package uabc.david.practica6algo2026.Vista;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Reúne todas las formas de convertir números a texto que usa la interfaz, para que cada
 * formato esté definido en un solo lugar. Todos los formatos usan punto decimal.
 */
public class FormatoTexto {
    private final int maximoCaracteresCelda = 900;

    /**
     * Texto de una celda de la tabla.
     */
    public String celda(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof Double) {
            return BigDecimal.valueOf((Double) valor).stripTrailingZeros().toPlainString();
        }
        String texto = valor.toString();
        if (texto.length() > maximoCaracteresCelda) {
            return texto.substring(0, maximoCaracteresCelda) + "…";
        }
        return texto;
    }

    /**
     * Tiempo de ejecución.
     */
    public String milisegundos(double milisegundos) {
        return String.format(Locale.US, "%,.3f ms", milisegundos);
    }

    /**
     * Porcentaje redondeado a entero.
     */
    public String porcentaje(int cantidad, int total) {
        if (total == 0) {
            return "0%";
        }
        return Math.round(cantidad * 100.0 / total) + "%";
    }

    /**
     * Cantidad con porcentaje de 2 decimales.
     */
    public String registrosConPorcentaje(int cantidad, int total) {
        double porcentaje = total == 0 ? 0.0 : cantidad * 100.0 / total;
        return registros(cantidad) + String.format(Locale.US, " (%.2f %%)", porcentaje);
    }

    /**
     * Cantidad de registros con separador de miles.
     */
    public String registros(int cantidad) {
        if (cantidad == 1) {
            return "1 registro";
        }
        return String.format(Locale.US, "%,d registros", cantidad);
    }

    /**
     * Conteo abreviado.
     */
    public String conteoCompacto(int cantidad) {
        if (cantidad >= 10_000) {
            return String.format(Locale.US, "%.1fk", cantidad / 1000.0);
        }
        return String.valueOf(cantidad);
    }

    /**
     * Límite de un histograma.
     */
    public String limiteHistograma(double valor, boolean esFecha) {
        if (esFecha) {
            return fecha(valor);
        }
        double absoluto = Math.abs(valor);
        if (absoluto >= 1_000_000) {
            return tresCifras(valor / 1_000_000) + "m";
        }
        if (absoluto >= 1_000) {
            return tresCifras(valor / 1_000) + "k";
        }
        return new BigDecimal(valor).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    /**
     * Valor con más detalle (para los tooltips del histograma).
     */
    public String valorExacto(double valor, boolean esFecha) {
        if (esFecha) {
            return fecha(Math.floor(valor));
        }
        if (valor == Math.rint(valor) && Math.abs(valor) < 1e15) {
            return String.format(Locale.US, "%,d", (long) valor);
        }
        if (Math.abs(valor) >= 1000) {
            return String.format(Locale.US, "%,.2f", valor);
        }
        return BigDecimal.valueOf(valor).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    /**
     * Número de día (días desde 1970-01-01) a fecha yyyy-MM-dd.
     */
    public String fecha(double numeroDeDia) {
        return LocalDate.ofEpochDay((long) numeroDeDia).toString();
    }

    private String tresCifras(double valor) {
        return new BigDecimal(valor).round(new MathContext(3)).stripTrailingZeros().toPlainString();
    }
}
