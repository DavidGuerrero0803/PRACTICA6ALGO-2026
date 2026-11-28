package uabc.david.practica6algo2026.Vista;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import uabc.david.practica6algo2026.Modelo.Cancion;
import uabc.david.practica6algo2026.Modelo.ResumenColumna;
import uabc.david.practica6algo2026.Vista.Resumen.FilaResumen;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Tabla con las 33 columnas del dataset.
 */
public class TablaCanciones {
    private final double margenCelda = 12;

    private final TableView<Cancion> tabla = new TableView<>();
    private final Label marcadorVacio = new Label("Cargando CSV…");
    private final FormatoTexto formato = new FormatoTexto();

    private final FilaResumen filaResumen = new FilaResumen();
    private final Cancion marcadorResumen = new Cancion(new ArrayList<>());

    private final HashMap<String, TableColumn<Cancion, Object>> columnasPorNombre = new HashMap<>();

    public TablaCanciones() {
        marcadorVacio.setStyle("-fx-text-fill: #9aa0a6;");
        tabla.setPlaceholder(marcadorVacio);
        evitarSeleccionarFilaResumen();
    }

    /**
     * Si el usuario hace clic en la fila de gráficas, se quita la selección.
     */
    private void evitarSeleccionarFilaResumen() {
        tabla.getSelectionModel().selectedItemProperty().addListener((observable, anterior, nueva) -> {
            if (nueva == marcadorResumen) {
                Platform.runLater(() -> tabla.getSelectionModel().clearSelection());
            }
        });
    }

    public void crearColumnas(ArrayList<String> nombres, Cancion muestra) {
        tabla.getColumns().clear();
        columnasPorNombre.clear();

        for (String nombre : nombres) {
            boolean numerica = muestra.esNumerica(nombre);
            TableColumn<Cancion, Object> columna = new TableColumn<>(nombre);

            columna.setCellValueFactory(datos -> new ReadOnlyObjectWrapper<>(valorDeCelda(datos.getValue(), nombre)));
            columna.setCellFactory(col -> crearCelda(columna, numerica));
            columna.setSortable(false);
            columna.setReorderable(false);
            columna.setPrefWidth(anchoInicial(nombre, numerica));
            if (numerica) {
                columna.setStyle("-fx-alignment: TOP-RIGHT;");
            } else {
                columna.setStyle("-fx-alignment: TOP-LEFT;");
            }

            tabla.getColumns().add(columna);
            columnasPorNombre.put(nombre, columna);
        }
    }

    private Object valorDeCelda(Cancion cancion, String columna) {
        if (cancion == marcadorResumen) {
            return filaResumen.getNodo(columna);
        }
        return formato.celda(cancion.getValor(columna));
    }

    /**
     * Crea una celda de la columna.
     */
    private TableCell<Cancion, Object> crearCelda(TableColumn<Cancion, Object> columna, boolean numerica) {
        TableCell<Cancion, Object> celda = new TableCell<>();
        Text texto = new Text();
        texto.wrappingWidthProperty().bind(columna.widthProperty().subtract(margenCelda));
        if (numerica) {
            texto.setTextAlignment(TextAlignment.RIGHT);
        }
        celda.itemProperty().addListener((observable, anterior, contenido) -> mostrarEnCelda(celda, texto, contenido));
        return celda;
    }

    private void mostrarEnCelda(TableCell<Cancion, Object> celda, Text texto, Object contenido) {
        celda.setText(null);
        if (contenido == null) {
            celda.setGraphic(null);
        } else if (contenido instanceof Node) {
            celda.setGraphic((Node) contenido);
        } else {
            texto.setText(contenido.toString());
            celda.setGraphic(texto);
        }
    }

    /**
     * Ancho inicial de cada columna, las de texto largo son más anchas
     * para que su contenido completo ocupe menos líneas.
     */
    private double anchoInicial(String nombre, boolean numerica) {
        double anchoEncabezado = nombre.length() * 7.6 + 28;
        if (numerica) {
            return Math.max(130, anchoEncabezado);
        }
        switch (nombre) {
            case "cot_rationale":
                return 560;
            case "evidence_span":
                return 380;
            case "spotify_track_preview_url":
                return 300;
            case "song_id":
            case "spotify_genre":
            case "spotify_track_album":
                return 260;
            case "performer":
            case "song":
                return 210;
            default:
                return Math.max(160, anchoEncabezado);
        }
    }

    /**
     * Crea las gráficas de la fila de resumen; cada una se ajusta al ancho de su columna.
     */
    public void setResumenes(ArrayList<ResumenColumna> resumenes) {
        HashMap<String, ReadOnlyDoubleProperty> anchos = new HashMap<>();
        for (String nombre : columnasPorNombre.keySet()) {
            anchos.put(nombre, columnasPorNombre.get(nombre).widthProperty());
        }
        filaResumen.construir(resumenes, anchos);
    }

    /**
     * Muestra las canciones, siempre con la fila de resumen en primer lugar.
     */
    public void mostrar(ArrayList<Cancion> canciones) {
        ArrayList<Cancion> filas = new ArrayList<>();
        if (!filaResumen.estaVacia()) {
            filas.add(marcadorResumen);
        }
        filas.addAll(canciones);
        tabla.getItems().setAll(filas);
        tabla.scrollTo(0);
    }

    /**
     * Desplaza la tabla horizontalmente hasta la columna indicada (la que se acaba de ordenar).
     */
    public void desplazarAColumna(String columna) {
        if (columnasPorNombre.containsKey(columna)) {
            tabla.scrollToColumn(columnasPorNombre.get(columna));
        }
    }

    /**
     * Cambia el mensaje de la tabla vacía cuando no se pudo leer el archivo.
     */
    public void mostrarErrorCarga() {
        marcadorVacio.setText("No se pudo leer datos_musica.csv");
        marcadorVacio.setStyle("-fx-text-fill: #d93025;");
    }

    /**
     * Nodo de la tabla para colocarlo en la ventana.
     * */
    public TableView<Cancion> getNodo() {
        return tabla;
    }
}
