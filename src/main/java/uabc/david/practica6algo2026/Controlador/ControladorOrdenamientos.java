package uabc.david.practica6algo2026.Controlador;

import javafx.application.Platform;
import javafx.concurrent.Task;
import uabc.david.practica6algo2026.Modelo.Cancion;
import uabc.david.practica6algo2026.Modelo.CatalogoCanciones;
import uabc.david.practica6algo2026.Modelo.CronometroOrdenamiento;
import uabc.david.practica6algo2026.Modelo.LectorCSV;
import uabc.david.practica6algo2026.Modelo.ResumenColumna;
import uabc.david.practica6algo2026.Vista.FormatoTexto;
import uabc.david.practica6algo2026.Vista.PanelControles;
import uabc.david.practica6algo2026.Vista.TablaCanciones;
import uabc.david.practica6algo2026.Vista.VentanaGraficaTiempos;
import uabc.david.practica6algo2026.Vista.VistaPrincipal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

/**
 * Carga el CSV en segundo plano y llena la tabla.
 * Extrae la columna elegida, mide los métodos en un hilo secundario y muestra el resultado.
 * Regresa la tabla al orden original.
 * Abre la ventana de tiempos.
 */
public class ControladorOrdenamientos {
    private final long tamanoPilaHilo = 1024L * 1024L * 1024L;

    private final LectorCSV lector;
    private final VistaPrincipal vista;
    private final PanelControles panel;
    private final TablaCanciones tabla;
    private final VentanaGraficaTiempos ventanaGrafica;

    private final CatalogoCanciones catalogo = new CatalogoCanciones();
    private final CronometroOrdenamiento<Double> cronometroNumerico = new CronometroOrdenamiento<>();
    private final CronometroOrdenamiento<String> cronometroTexto = new CronometroOrdenamiento<>();
    private final FormatoTexto formato = new FormatoTexto();

    public ControladorOrdenamientos(LectorCSV lector, VistaPrincipal vista, VentanaGraficaTiempos ventanaGrafica) {
        this.lector = lector;
        this.vista = vista;
        this.panel = vista.getPanelControles();
        this.tabla = vista.getTablaCanciones();
        this.ventanaGrafica = ventanaGrafica;

        ArrayList<String> metodos = cronometroNumerico.getNombresMetodos();
        panel.setMetodos(metodos);
        ventanaGrafica.setAlgoritmos(metodos);
    }

    /**
     * Registra los eventos de los botones e inicia la carga del dataset.
     */
    public void iniciar() {
        panel.setOnOrdenar(() -> ordenar());
        panel.setOnRestablecer(() -> restablecer());
        panel.setOnVerGrafica(() -> ventanaGrafica.mostrar());
        cargarDatos();
    }

    /**
     * Lee el CSV y calcula los resúmenes en un hilo aparte para no congelar la ventana.
     */
    private void cargarDatos() {
        panel.setCargando(true);
        Thread hiloCarga = new Thread(() -> {
            try {
                catalogo.cargar(lector);
                ArrayList<ResumenColumna> resumenes = crearResumenes();
                Platform.runLater(() -> alTerminarCarga(resumenes));
            } catch (IOException | RuntimeException error) {
                Platform.runLater(() -> alFallarCarga(error));
            }
        }, "hilo-carga-csv");
        hiloCarga.setDaemon(true);
        hiloCarga.start();
    }

    /**
     * Un resumen por columna, calculado una sola vez sobre el orden original.
     */
    private ArrayList<ResumenColumna> crearResumenes() {
        ArrayList<Cancion> canciones = catalogo.getCanciones();
        ArrayList<ResumenColumna> resumenes = new ArrayList<>();
        for (String columna : catalogo.getColumnas()) {
            resumenes.add(new ResumenColumna(columna, canciones));
        }
        return resumenes;
    }

    private void alTerminarCarga(ArrayList<ResumenColumna> resumenes) {
        panel.setCargando(false);
        if (catalogo.estaVacio()) {
            tabla.mostrarErrorCarga();
            vista.mostrarError("Error al cargar el dataset", "El archivo no contiene registros.");
            return;
        }
        ArrayList<String> columnas = catalogo.getColumnas();
        tabla.crearColumnas(columnas, catalogo.getMuestra());
        tabla.setResumenes(resumenes);
        tabla.mostrar(catalogo.getCanciones());
        panel.setColumnas(columnas);
        vista.setResumen(String.format(Locale.US, "%,d registros · %d columnas",
                catalogo.getCantidad(), columnas.size()));
        panel.setEstado(String.format(Locale.US, "%,d canciones cargadas. Elige una columna y un método.",
                catalogo.getCantidad()));
    }

    private void alFallarCarga(Exception error) {
        panel.setCargando(false);
        panel.setEstado("No se pudieron cargar los datos.");
        tabla.mostrarErrorCarga();
        vista.mostrarError("Error al cargar el dataset", error.getMessage());
    }

    private void ordenar() {
        String columna = panel.getColumnaSeleccionada();
        if (columna == null || catalogo.estaVacio()) {
            return;
        }
        ArrayList<String> metodos = new ArrayList<>();
        if (panel.isUsarTodos()) {
            metodos.addAll(cronometroNumerico.getNombresMetodos());
        } else {
            metodos.add(panel.getMetodoSeleccionado());
        }
        HashMap<String, Double> tiempos = new HashMap<>();

        Task<ArrayList<Cancion>> tarea;
        if (catalogo.esColumnaNumerica(columna)) {
            Double[] valores = catalogo.extraerColumnaNumerica(columna);
            tarea = crearTarea(columna, valores, cronometroNumerico, metodos, tiempos);
        } else {
            String[] valores = catalogo.extraerColumnaTexto(columna);
            tarea = crearTarea(columna, valores, cronometroTexto, metodos, tiempos);
        }

        tarea.setOnSucceeded(evento -> alTerminarOrdenamiento(columna, tiempos, tarea.getValue()));
        tarea.setOnFailed(evento -> alFallarOrdenamiento(tarea.getException()));

        panel.setOrdenando(true);
        panel.seguirEstado(tarea.messageProperty());
        Thread hilo = new Thread(null, tarea, "hilo-ordenamientos", tamanoPilaHilo);
        hilo.setDaemon(true);
        hilo.start();
    }

    /**
     * Tarea en segundo plano que ejecuta los métodos elegidos, uno tras otro.
     */
    private <T extends Comparable<T>> Task<ArrayList<Cancion>> crearTarea(String columna, T[] original,
                                                                          CronometroOrdenamiento<T> cronometro, ArrayList<String> metodos, HashMap<String, Double> tiempos) {
        return new Task<ArrayList<Cancion>>() {
            @Override
            protected ArrayList<Cancion> call() {
                T[] ultimoOrdenado = original;
                for (int i = 0; i < metodos.size(); i++) {
                    String metodo = metodos.get(i);
                    updateMessage("Ordenando \"" + columna + "\" con " + metodo
                            + " (" + (i + 1) + " de " + metodos.size() + ")…");
                    T[] copia = original.clone();
                    double milisegundos = cronometro.medirMilisegundos(metodo, copia);
                    if (!cronometro.estaOrdenado(copia)) {
                        throw new IllegalStateException(metodo + " no dejó el arreglo ordenado.");
                    }
                    tiempos.put(metodo, milisegundos);
                    ultimoOrdenado = copia;
                }
                return catalogo.reordenarSegun(original, ultimoOrdenado);
            }
        };
    }

    private void alTerminarOrdenamiento(String columna, HashMap<String, Double> tiempos, ArrayList<Cancion> ordenadas) {
        panel.setOrdenando(false);
        panel.setEstado(describirResultado(columna, tiempos));
        tabla.mostrar(ordenadas);
        tabla.desplazarAColumna(columna);
        ventanaGrafica.registrarResultados(columna, tiempos);
    }

    /**
     * Mensaje final del estado.
     */
    private String describirResultado(String columna, HashMap<String, Double> tiempos) {
        if (tiempos.size() == 1) {
            String metodo = tiempos.keySet().iterator().next();
            return metodo + " ordenó \"" + columna + "\" en " + formato.milisegundos(tiempos.get(metodo)) + ".";
        }
        String masRapido = null;
        for (String metodo : tiempos.keySet()) {
            if (masRapido == null || tiempos.get(metodo) < tiempos.get(masRapido)) {
                masRapido = metodo;
            }
        }
        return "Se ordenó \"" + columna + "\" con los " + tiempos.size() + " métodos.\n"
                + "Más rápido: " + masRapido + " (" + formato.milisegundos(tiempos.get(masRapido)) + ").";
    }

    private void alFallarOrdenamiento(Throwable error) {
        panel.setOrdenando(false);
        panel.setEstado("El ordenamiento falló.");
        String detalle;
        if (error instanceof StackOverflowError) {
            detalle = "Se desbordó la pila del hilo de ordenamiento (StackOverflowError).";
        } else {
            detalle = String.valueOf(error.getMessage());
        }
        vista.mostrarError("Error durante el ordenamiento", detalle);
    }

    private void restablecer() {
        tabla.mostrar(catalogo.getCanciones());
        panel.setEstado("Tabla restablecida al orden original del dataset.");
    }
}
