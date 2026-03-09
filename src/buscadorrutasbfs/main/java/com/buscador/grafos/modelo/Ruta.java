package buscadorrutasbfs.main.java.com.buscador.grafos.modelo;

import java.util.ArrayList;
import java.util.List;

public class Ruta {
    private List<Nodo> nodos;
    private int distancia;
    private boolean encontrada;
    
    public Ruta(boolean encontrada) {
        this.nodos = new ArrayList<>();
        this.distancia = -1;
        this.encontrada = encontrada;
    }
    
    public void agregarNodo(Nodo nodo) {
        nodos.add(nodo);
        if (nodos.size() > 1) {
            distancia = nodos.size() - 1;
        }
    }
    
    public List<Nodo> getNodos() {
        return new ArrayList<>(nodos);
    }
    
    public int getDistancia() {
        return distancia;
    }
    
    public boolean isEncontrada() {
        return encontrada;
    }
    
    public List<String> toListaEtiquetas() {
        List<String> etiquetas = new ArrayList<>();
        for (Nodo nodo : nodos) {
            etiquetas.add(nodo.getEtiqueta());
        }
        return etiquetas;
    }
    
    @Override
    public String toString() {
        if (!encontrada || nodos.isEmpty()) {
            return "No hay ruta disponible";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nodos.size(); i++) {
            if (i > 0) {
                sb.append(" → ");
            }
            sb.append(nodos.get(i).getEtiqueta());
        }
        return sb.toString();
    }
}