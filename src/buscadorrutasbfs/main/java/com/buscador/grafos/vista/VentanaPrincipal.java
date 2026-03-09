package buscadorrutasbfs.main.java.com.buscador.grafos.vista;

import buscadorrutasbfs.main.java.com.buscador.grafos.controlador.ControladorBuscador;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Grafo;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Nodo;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.scene.layout.VBox;

import javafx.scene.control.TextArea;

public class VentanaPrincipal implements Initializable {
    
    @FXML private TextField txtNodo;
    @FXML private ComboBox<String> cmbOrigen;
    @FXML private ComboBox<String> cmbDestino;
    @FXML private ComboBox<String> cmbOrigenArista;
    @FXML private ComboBox<String> cmbDestinoArista;
    @FXML private RadioButton rbNoDirigido;
    @FXML private RadioButton rbDirigido;
    @FXML private ToggleGroup tgTipoGrafo;
    @FXML private Label lblMensaje;
    @FXML private TextArea txtPasoAPaso;
    @FXML private Pane panelGrafico;
    @FXML private VBox panelPasoAPaso;
    @FXML private Button btnPasoAnterior;
    @FXML private Button btnPaoSiguiente;
    @FXML private Label lblPasoActual;
    
    private ControladorBuscador controlador;
    private VisualizadorGrafo visualizador;
    private List<String> pasosActuales;
    private int pasoActualIndex;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        controlador = new ControladorBuscador(this);
        
        visualizador = new VisualizadorGrafo(panelGrafico.getWidth(), panelGrafico.getHeight());
        panelGrafico.getChildren().add(visualizador);
        
        visualizador.widthProperty().bind(panelGrafico.widthProperty());
        visualizador.heightProperty().bind(panelGrafico.heightProperty());
        
        rbNoDirigido.setSelected(true);
        panelPasoAPaso.setVisible(false);
        
        txtNodo.setPromptText("Ej: A, B, C...");
        txtNodo.setText("A");
        
        // Pasar el estado del RadioButton al controlador
        controlador.setRbDirigido(rbDirigido.isSelected());
        
        mostrarMensaje("Listo");
    }
    
    @FXML
    private void handleAgregarNodo() {
        String etiqueta = txtNodo.getText().trim();
        
        if (etiqueta.isEmpty()) {
            mostrarError("Ingresa una etiqueta para el nodo");
            return;
        }
        
        controlador.manejarAgregarNodo(etiqueta, etiqueta);
        txtNodo.clear();
        txtNodo.requestFocus();
    }
    
    @FXML
    private void handleAgregarArista() {
        String origen = cmbOrigenArista.getValue();
        String destino = cmbDestinoArista.getValue();
        
        if (origen == null || destino == null) {
            mostrarError("Selecciona origen y destino");
            return;
        }
        
        if (origen.equals(destino)) {
            mostrarError("Origen y destino deben ser diferentes");
            return;
        }
        
        controlador.manejarAgregarArista(origen, destino);
    }
    
    @FXML
    private void handleBuscar() {
        String origen = cmbOrigen.getValue();
        String destino = cmbDestino.getValue();
        
        if (origen == null || destino == null) {
            mostrarError("Selecciona origen y destino");
            return;
        }
        
        controlador.manejarBuscar(origen, destino);
    }
    
    @FXML
    private void handleVerPasoAPaso() {
        controlador.manejarVisualizarPasoAPaso();
    }
    
@FXML
private void handleGuardar() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Guardar Grafo");
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("Archivo de texto", "*.txt")
    );
    
    File archivo = fileChooser.showSaveDialog(null);
    if (archivo != null) {
        // Asegurar extensión .txt
        String ruta = archivo.getAbsolutePath();
        if (!ruta.toLowerCase().endsWith(".txt")) {
            ruta += ".txt";
        }
        controlador.manejarGuardar(ruta);
    }
}
    
@FXML
private void handleCargar() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Cargar Grafo");
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("Archivo de texto", "*.txt")
    );
    
    File archivo = fileChooser.showOpenDialog(null);
    if (archivo != null) {
        controlador.manejarCargar(archivo.getAbsolutePath());
    }
}
    
    @FXML
    private void handleLimpiar() {
        controlador.manejarLimpiar();
    }
    
    @FXML
    private void handleCambiarTipoGrafo() {
        boolean dirigido = rbDirigido.isSelected();
        controlador.setRbDirigido(dirigido);
        controlador.manejarCambiarTipoGrafo(dirigido);
    }
    
    @FXML
    private void handlePasoAnterior() {
        if (pasosActuales != null && pasoActualIndex > 0) {
            pasoActualIndex--;
            mostrarPasoActual();
        }
    }
    
    @FXML
    private void handlePaoSiguiente() {
        if (pasosActuales != null && pasoActualIndex < pasosActuales.size() - 1) {
            pasoActualIndex++;
            mostrarPasoActual();
        }
    }
    
    @FXML
    private void handleCerrarPasoAPaso() {
        panelPasoAPaso.setVisible(false);
    }
    
    public void agregarNodoAListas(String id) {
        cmbOrigen.getItems().add(id);
        cmbDestino.getItems().add(id);
        cmbOrigenArista.getItems().add(id);
        cmbDestinoArista.getItems().add(id);
    }
    
    public void actualizarVisualizacion(Grafo grafo) {
        visualizador.dibujarGrafo(grafo);
    }
    
    public void resaltarRutaGrafico(List<Nodo> ruta) {
        visualizador.resaltarRuta(ruta);
    }
    
    // ELIMINADO: mostrarRutaTexto ya no se usa
    

    public void mostrarPasoAPaso(List<String> pasos) {
    // Crear un Alert personalizado
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Paso a Paso - BFS");
    alert.setHeaderText("👣 Explicación del algoritmo");
    
    // Construir el texto con todos los pasos numerados
    StringBuilder contenido = new StringBuilder();
    for (int i = 0; i < pasos.size(); i++) {
        contenido.append("Paso ").append(i + 1).append(": ").append(pasos.get(i)).append("\n");
    }
    
    // Crear un TextArea para mostrar el contenido (permite scroll)
    TextArea textArea = new TextArea(contenido.toString());
    textArea.setEditable(false);
    textArea.setWrapText(true);
    textArea.setPrefWidth(500);
    textArea.setPrefHeight(400);
    textArea.setStyle(
        "-fx-control-inner-background: #1a1a1a; " +
        "-fx-text-fill: #f97316; " +
        "-fx-font-family: 'Monospaced'; " +
        "-fx-font-size: 13px;"
    );
    
    // Poner el TextArea en el Alert
    alert.getDialogPane().setContent(textArea);
    alert.getDialogPane().setStyle(
        "-fx-background-color: #121212; " +
        "-fx-border-color: #f97316; " +
        "-fx-border-width: 2;"
    );
    
    // Personalizar botones
    alert.getDialogPane().lookupButton(ButtonType.OK).setStyle(
        "-fx-background-color: #f97316; " +
        "-fx-text-fill: #121212; " +
        "-fx-font-weight: bold; " +
        "-fx-background-radius: 5;"
    );
    
    // Mostrar
    alert.showAndWait();
}
    
    private void mostrarPasoActual() {
        if (pasosActuales != null && pasoActualIndex >= 0 && pasoActualIndex < pasosActuales.size()) {
            txtPasoAPaso.setText(pasosActuales.get(pasoActualIndex));
            lblPasoActual.setText((pasoActualIndex + 1) + "/" + pasosActuales.size());
        }
    }
    
    public void mostrarMensaje(String mensaje) {
        lblMensaje.setText("✓ " + mensaje);
    }
    
    public void mostrarError(String error) {
        lblMensaje.setText("✗ " + error);
        
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(error);
        alert.showAndWait();
    }
    
    public boolean confirmarCambio(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    
    public void limpiarTodo() {
        cmbOrigen.getItems().clear();
        cmbDestino.getItems().clear();
        cmbOrigenArista.getItems().clear();
        cmbDestinoArista.getItems().clear();
        txtNodo.clear();
        txtNodo.setText("A");
        txtPasoAPaso.clear();
        panelPasoAPaso.setVisible(false);
        visualizador.dibujarGrafo(null);
        mostrarMensaje("Nuevo grafo");
    }
}