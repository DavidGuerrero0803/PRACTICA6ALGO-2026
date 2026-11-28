package uabc.david.practica6algo2026.Vista;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * Panel izquierdo de la ventana principal, selector de columna, selector de metodo,
 * casilla "Usar todos los ordenamientos", los botones Ordenar, Restablecer y Ver gráfica,
 * y abajo el estado (qué se está ordenando y el resultado).
 */
public class PanelControles {
    private final VBox panel = new VBox(10);
    private final ComboBox<String> comboColumna = new ComboBox<>();
    private final ComboBox<String> comboMetodo = new ComboBox<>();
    private final CheckBox chkTodos = new CheckBox("Usar todos los ordenamientos");
    private final Button btnOrdenar = new Button("Ordenar");
    private final Button btnRestablecer = new Button("Restablecer");
    private final Button btnGrafica = new Button("Ver gráfica comparativa");
    private final Label lblEstado = new Label("Cargando datos_musica.csv…");
    private final BooleanProperty ocupado = new SimpleBooleanProperty(true);
    private final BooleanProperty datosCargados = new SimpleBooleanProperty(false);

    public PanelControles() {
        construir();
        configurarHabilitado();
    }

    private void construir() {
        Label titulo = new Label("Ordenamientos");
        titulo.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        comboColumna.setPromptText("Elige una columna");
        comboColumna.setMaxWidth(Double.MAX_VALUE);
        comboColumna.setVisibleRowCount(16);
        comboMetodo.setMaxWidth(Double.MAX_VALUE);
        chkTodos.setStyle("-fx-text-fill: #e5e7eb; -fx-font-size: 13px;");

        String estiloPrimario = "-fx-background-color: #20beff; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 10 12 10 12; -fx-cursor: hand;";
        String estiloSecundario = "-fx-background-color: #374151; -fx-text-fill: #f3f4f6; -fx-font-size: 13px;"
                + "-fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-cursor: hand;";
        btnOrdenar.setStyle(estiloPrimario);
        btnRestablecer.setStyle(estiloSecundario);
        btnGrafica.setStyle(estiloSecundario);
        btnOrdenar.setMaxWidth(Double.MAX_VALUE);
        btnRestablecer.setMaxWidth(Double.MAX_VALUE);
        btnGrafica.setMaxWidth(Double.MAX_VALUE);

        // El espaciador empuja el estado hasta la parte inferior del panel.
        Region espaciador = new Region();
        VBox.setVgrow(espaciador, Priority.ALWAYS);

        panel.getChildren().addAll(
                titulo, crearSeparador(),
                crearEtiquetaSeccion("1. Columna a ordenar"), comboColumna,
                crearEtiquetaSeccion("2. Método de ordenamiento"), comboMetodo,
                chkTodos, crearSeparador(),
                btnOrdenar, btnRestablecer, btnGrafica,
                espaciador, crearSeccionEstado());
        panel.setPadding(new Insets(22, 18, 18, 18));
        panel.setPrefWidth(290);
        panel.setMinWidth(260);
        panel.setStyle("-fx-background-color: #1f2937;");
    }

    private Label crearEtiquetaSeccion(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setStyle("-fx-text-fill: #e5e7eb; -fx-font-size: 13px; -fx-font-weight: bold;");
        etiqueta.setPadding(new Insets(6, 0, 0, 0));
        return etiqueta;
    }

    /**
     * Título "Estado" y el mensaje actual en blanco, sin fondo.
     */
    private VBox crearSeccionEstado() {
        Label lblTitulo = new Label("Estado");
        lblTitulo.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11px; -fx-font-weight: bold;");
        lblEstado.setWrapText(true);
        lblEstado.setMinHeight(Region.USE_PREF_SIZE);
        lblEstado.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        return new VBox(6, lblTitulo, lblEstado);
    }

    private Separator crearSeparador() {
        Separator separador = new Separator();
        separador.setOpacity(0.3);
        return separador;
    }

    /**
     * Mientras está ocupado o sin datos, se deshabilita excepto "Ver gráfica".
     * La casilla "todos" deshabilita solo el selector de la función, Ordenar sigue disponible.
     */
    private void configurarHabilitado() {
        comboMetodo.disableProperty().bind(chkTodos.selectedProperty().or(ocupado).or(datosCargados.not()));
        comboColumna.disableProperty().bind(ocupado.or(datosCargados.not()));
        chkTodos.disableProperty().bind(ocupado.or(datosCargados.not()));
        btnOrdenar.disableProperty().bind(ocupado.or(datosCargados.not()));
        btnRestablecer.disableProperty().bind(ocupado.or(datosCargados.not()));
    }

    public void setOnOrdenar(Runnable accion) {
        btnOrdenar.setOnAction(evento -> accion.run());
    }

    public void setOnRestablecer(Runnable accion) {
        btnRestablecer.setOnAction(evento -> accion.run());
    }

    public void setOnVerGrafica(Runnable accion) {
        btnGrafica.setOnAction(evento -> accion.run());
    }

    public String getColumnaSeleccionada() {
        return comboColumna.getValue();
    }

    public String getMetodoSeleccionado() {
        return comboMetodo.getValue();
    }

    public boolean isUsarTodos() {
        return chkTodos.isSelected();
    }


    public void setMetodos(ArrayList<String> metodos) {
        comboMetodo.getItems().setAll(metodos);
        comboMetodo.getSelectionModel().selectFirst();
    }

    /** Llena el selector de columnas y deja elegida "song_id". */
    public void setColumnas(ArrayList<String> columnas) {
        comboColumna.getItems().setAll(columnas);
        if (columnas.contains("song_id")) {
            comboColumna.getSelectionModel().select("song_id");
        } else if (!columnas.isEmpty()) {
            comboColumna.getSelectionModel().selectFirst();
        }
        datosCargados.set(!columnas.isEmpty());
    }

    /** Muestra un mensaje fijo en el estado. */
    public void setEstado(String mensaje) {
        lblEstado.textProperty().unbind();
        lblEstado.setText(mensaje);
    }

    /**
     * El estado muestra lo que publique la tarea en segundo plano.
     */
    public void seguirEstado(ReadOnlyStringProperty mensajeDeTarea) {
        lblEstado.textProperty().bind(mensajeDeTarea);
    }

    /**
     * Bloquea los controles mientras se cargan los datos.
     */
    public void setCargando(boolean cargando) {
        ocupado.set(cargando);
    }

    /**
     * Bloquea los controles y cambia el texto del botón mientras se ordena.
     */
    public void setOrdenando(boolean ordenando) {
        ocupado.set(ordenando);
        if (ordenando) {
            btnOrdenar.setText("Ordenando…");
        } else {
            btnOrdenar.setText("Ordenar");
        }
    }

    /**
     * Nodo del panel para colocarlo en la ventana.
     */
    public VBox getNodo() {
        return panel;
    }
}
