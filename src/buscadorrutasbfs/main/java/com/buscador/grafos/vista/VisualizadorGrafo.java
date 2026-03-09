package buscadorrutasbfs.main.java.com.buscador.grafos.vista;

import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Grafo;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Nodo;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Arista;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VisualizadorGrafo extends Canvas {
    
    private Grafo grafo;
    private List<Nodo> rutaResaltada;
    private Map<Nodo, Punto> posiciones;
    private static final double RADIO_NODO = 20;
    private static final double PADDING = 50;
    
    // Colores del theme naranja
    private static final Color COLOR_FONDO = Color.rgb(18, 18, 18);
    private static final Color COLOR_NODO_BORDE = Color.rgb(249, 115, 22); // Naranja brillante
    private static final Color COLOR_NODO_INTERIOR = Color.rgb(249, 115, 22, 0.2);
    private static final Color COLOR_TEXTO = Color.rgb(249, 115, 22);
    private static final Color COLOR_ARISTA_NORMAL = Color.rgb(75, 75, 75);
    private static final Color COLOR_ARISTA_RUTA = Color.rgb(249, 115, 22);
    private static final Color COLOR_FLECHA = Color.rgb(249, 115, 22, 0.8);
    
    private class Punto {
        double x, y;
        Punto(double x, double y) { this.x = x; this.y = y; }
    }
    
    public VisualizadorGrafo(double ancho, double alto) {
        super(ancho, alto);
        this.posiciones = new HashMap<>();
        
        widthProperty().addListener((obs, oldVal, newVal) -> {
            if (grafo != null) dibujar();
        });
        
        heightProperty().addListener((obs, oldVal, newVal) -> {
            if (grafo != null) dibujar();
        });
    }
    
    public void dibujarGrafo(Grafo grafo) {
        this.grafo = grafo;
        this.rutaResaltada = null;
        if (grafo == null || grafo.getNumNodos() == 0) {
            GraphicsContext gc = getGraphicsContext2D();
            gc.setFill(COLOR_FONDO);
            gc.fillRect(0, 0, getWidth(), getHeight());
            return;
        }
        
        calcularPosiciones();
        dibujar();
    }
    
    public void resaltarRuta(List<Nodo> ruta) {
        this.rutaResaltada = ruta;
        dibujar();
    }
    
    private void calcularPosiciones() {
        posiciones.clear();
        int n = grafo.getNumNodos();
        
        double ancho = getWidth();
        double alto = getHeight();
        
        if (ancho <= 0 || alto <= 0) return;
        
        double areaAncho = ancho - 2 * PADDING;
        double areaAlto = alto - 2 * PADDING;
        double radio = Math.min(areaAncho, areaAlto) * 0.35;
        
        double centroX = ancho / 2;
        double centroY = alto / 2;
        
        for (int i = 0; i < n; i++) {
            double angulo = 2 * Math.PI * i / n - Math.PI / 2;
            double x = centroX + radio * Math.cos(angulo);
            double y = centroY + radio * Math.sin(angulo);
            
            x = Math.max(PADDING, Math.min(ancho - PADDING, x));
            y = Math.max(PADDING, Math.min(alto - PADDING, y));
            
            posiciones.put(grafo.getNodos().get(i), new Punto(x, y));
        }
    }
    
    private void dibujar() {
        GraphicsContext gc = getGraphicsContext2D();
        
        // Fondo oscuro
        gc.setFill(COLOR_FONDO);
        gc.fillRect(0, 0, getWidth(), getHeight());
        
        if (grafo == null) return;
        
        boolean esDirigido = grafo.esDirigido();
        
        // Dibujar aristas
        for (Arista arista : grafo.getAristas()) {
            Punto p1 = posiciones.get(arista.getOrigen());
            Punto p2 = posiciones.get(arista.getDestino());
            
            if (p1 != null && p2 != null) {
                boolean esRuta = esAristaEnRuta(arista);
                
                if (esDirigido) {
                    dibujarAristaDirigida(gc, p1, p2, esRuta);
                } else {
                    dibujarAristaNoDirigida(gc, p1, p2, esRuta);
                }
            }
        }
        
        // Dibujar nodos
        for (Nodo nodo : grafo.getNodos()) {
            Punto p = posiciones.get(nodo);
            if (p != null) {
                boolean esRuta = esNodoEnRuta(nodo);
                dibujarNodo(gc, p, nodo.getEtiqueta(), esRuta);
            }
        }
    }
    
    private void dibujarAristaNoDirigida(GraphicsContext gc, Punto p1, Punto p2, boolean esRuta) {
        double dx = p2.x - p1.x;
        double dy = p2.y - p1.y;
        double angulo = Math.atan2(dy, dx);
        
        double x1 = p1.x + Math.cos(angulo) * RADIO_NODO;
        double y1 = p1.y + Math.sin(angulo) * RADIO_NODO;
        double x2 = p2.x - Math.cos(angulo) * RADIO_NODO;
        double y2 = p2.y - Math.sin(angulo) * RADIO_NODO;
        
        if (esRuta) {
            gc.setStroke(COLOR_ARISTA_RUTA);
            gc.setLineWidth(3);
        } else {
            gc.setStroke(COLOR_ARISTA_NORMAL);
            gc.setLineWidth(1.5);
        }
        
        gc.strokeLine(x1, y1, x2, y2);
    }
    
    private void dibujarAristaDirigida(GraphicsContext gc, Punto p1, Punto p2, boolean esRuta) {
        double dx = p2.x - p1.x;
        double dy = p2.y - p1.y;
        double angulo = Math.atan2(dy, dx);
        
        double x1 = p1.x + Math.cos(angulo) * RADIO_NODO;
        double y1 = p1.y + Math.sin(angulo) * RADIO_NODO;
        double x2 = p2.x - Math.cos(angulo) * (RADIO_NODO + 10);
        double y2 = p2.y - Math.sin(angulo) * (RADIO_NODO + 10);
        
        // Dibujar línea
        if (esRuta) {
            gc.setStroke(COLOR_ARISTA_RUTA);
            gc.setLineWidth(3);
        } else {
            gc.setStroke(COLOR_ARISTA_NORMAL);
            gc.setLineWidth(1.5);
        }
        gc.strokeLine(x1, y1, x2, y2);
        
        // Dibujar flecha
        double tamanoFlecha = 12;
        double angulo1 = angulo + Math.PI / 6;
        double angulo2 = angulo - Math.PI / 6;
        
        double xPunta1 = x2 - tamanoFlecha * Math.cos(angulo1);
        double yPunta1 = y2 - tamanoFlecha * Math.sin(angulo1);
        double xPunta2 = x2 - tamanoFlecha * Math.cos(angulo2);
        double yPunta2 = y2 - tamanoFlecha * Math.sin(angulo2);
        
        gc.setFill(esRuta ? COLOR_ARISTA_RUTA : COLOR_FLECHA);
        gc.setStroke(esRuta ? COLOR_ARISTA_RUTA : COLOR_FLECHA);
        
        gc.beginPath();
        gc.moveTo(x2, y2);
        gc.lineTo(xPunta1, yPunta1);
        gc.lineTo(xPunta2, yPunta2);
        gc.closePath();
        gc.fill();
        gc.stroke();
    }
    
    private void dibujarNodo(GraphicsContext gc, Punto p, String etiqueta, boolean esRuta) {
        // Sombra
        gc.setFill(Color.rgb(0, 0, 0, 0.3));
        gc.fillOval(p.x - RADIO_NODO + 2, p.y - RADIO_NODO + 2, RADIO_NODO * 2, RADIO_NODO * 2);
        
        // Interior del nodo
        gc.setFill(COLOR_NODO_INTERIOR);
        gc.fillOval(p.x - RADIO_NODO, p.y - RADIO_NODO, RADIO_NODO * 2, RADIO_NODO * 2);
        
        // Borde del nodo
        if (esRuta) {
            gc.setStroke(COLOR_ARISTA_RUTA);
            gc.setLineWidth(4);
        } else {
            gc.setStroke(COLOR_NODO_BORDE);
            gc.setLineWidth(2.5);
        }
        gc.strokeOval(p.x - RADIO_NODO, p.y - RADIO_NODO, RADIO_NODO * 2, RADIO_NODO * 2);
        
        // Etiqueta
        gc.setFill(esRuta ? COLOR_ARISTA_RUTA : COLOR_TEXTO);
        gc.setFont(new Font("Arial Bold", 14));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(etiqueta, p.x, p.y + 5);
    }
    
    private boolean esNodoEnRuta(Nodo nodo) {
        if (rutaResaltada == null) return false;
        return rutaResaltada.contains(nodo);
    }
    
    private boolean esAristaEnRuta(Arista arista) {
        if (rutaResaltada == null || rutaResaltada.size() < 2) return false;
        
        for (int i = 0; i < rutaResaltada.size() - 1; i++) {
            Nodo actual = rutaResaltada.get(i);
            Nodo siguiente = rutaResaltada.get(i + 1);
            
            if (arista.getOrigen().equals(actual) && arista.getDestino().equals(siguiente)) {
                return true;
            }
            
            if (!grafo.esDirigido() && 
                arista.getOrigen().equals(siguiente) && 
                arista.getDestino().equals(actual)) {
                return true;
            }
        }
        
        return false;
    }
}