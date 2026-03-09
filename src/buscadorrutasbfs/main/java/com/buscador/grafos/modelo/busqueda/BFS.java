package buscadorrutasbfs.main.java.com.buscador.grafos.modelo.busqueda;

import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Grafo;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Ruta;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Nodo;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

public class BFS extends Buscador {
    
    public BFS(Grafo grafo) {
        super(grafo);
    }
    
    @Override
    public Ruta buscarRuta(String origenId, String destinoId) {
        limpiarBitacora();
        grafo.resetNodos();
        
        Nodo origen = grafo.buscarNodoPorId(origenId);
        Nodo destino = grafo.buscarNodoPorId(destinoId);
        
        if (origen == null || destino == null) {
            registrarPaso("Error: El nodo origen o destino no existe");
            return new Ruta(false);
        }
        
        if (origen.equals(destino)) {
            registrarPaso("El origen y destino son el mismo nodo");
            Ruta ruta = new Ruta(true);
            ruta.agregarNodo(origen);
            return ruta;
        }
        
        registrarPaso("Iniciando BFS desde nodo: " + origen.getEtiqueta());
        
        Queue<Nodo> cola = new LinkedList<>();
        origen.setVisitado(true);
        origen.setDistancia(0);
        cola.offer(origen);
        
        registrarPaso("Nodo " + origen.getEtiqueta() + " encolado (distancia 0)");
        
        boolean destinoEncontrado = false;
        
        while (!cola.isEmpty() && !destinoEncontrado) {
            Nodo actual = cola.poll();
            registrarPaso("Procesando nodo: " + actual.getEtiqueta() + 
                         " (distancia " + actual.getDistancia() + ")");
            
            List<Nodo> vecinos = grafo.getVecinos(actual);
            
            for (Nodo vecino : vecinos) {
                if (!vecino.isVisitado()) {
                    vecino.setVisitado(true);
                    vecino.setDistancia(actual.getDistancia() + 1);
                    vecino.setPredecesor(actual);
                    cola.offer(vecino);
                    
                    registrarPaso("  Descubierto nodo: " + vecino.getEtiqueta() + 
                                 " (distancia " + vecino.getDistancia() + 
                                 ", predecesor " + actual.getEtiqueta() + ")");
                    
                    if (vecino.equals(destino)) {
                        registrarPaso("  ¡Nodo DESTINO encontrado!");
                        destinoEncontrado = true;
                        break;
                    }
                }
            }
        }
        
        if (destinoEncontrado) {
            registrarPaso("Reconstruyendo ruta desde " + destino.getEtiqueta() + 
                         " hasta " + origen.getEtiqueta());
            
            Ruta ruta = reconstruirRuta(destino);
            registrarPaso("Ruta encontrada: " + ruta.toString() + 
                         " (distancia " + ruta.getDistancia() + ")");
            return ruta;
        } else {
            registrarPaso("No se encontró una ruta entre " + 
                         origen.getEtiqueta() + " y " + destino.getEtiqueta());
            return new Ruta(false);
        }
    }
    
    private Ruta reconstruirRuta(Nodo destino) {
        Ruta ruta = new Ruta(true);
        Stack<Nodo> pila = new Stack<>();
        Nodo actual = destino;
        
        while (actual != null) {
            pila.push(actual);
            actual = actual.getPredecesor();
        }
        
        while (!pila.isEmpty()) {
            ruta.agregarNodo(pila.pop());
        }
        
        return ruta;
    }
}