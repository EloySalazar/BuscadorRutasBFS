package buscadorrutasbfs.main.java.com.buscador.grafos.modelo.util;

import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Grafo;

public class Validador {
    
    public static boolean validarNodoExistente(Grafo grafo, String id) {
        return grafo.buscarNodoPorId(id) != null;
    }
    
    public static boolean validarOrigenDestinoDiferentes(String origenId, String destinoId) {
        return !origenId.equals(destinoId);
    }
    
    public static boolean validarGrafoNoVacio(Grafo grafo) {
        return grafo.getNumNodos() > 0;
    }
    
    public static boolean validarIdNodo(String id) {
        return id != null && !id.trim().isEmpty();
    }
}