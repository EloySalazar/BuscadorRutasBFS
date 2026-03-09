package buscadorrutasbfs.main.java.com.buscador.grafos.modelo;

import java.util.ArrayList;
import java.util.List;

public class Grafo {
    private boolean esDirigido;
    private List<Nodo> nodos;
    private List<Arista> aristas;
    
    public Grafo(boolean esDirigido) {
        this.esDirigido = esDirigido;
        this.nodos = new ArrayList<>();
        this.aristas = new ArrayList<>();
    }
    
    public boolean agregarNodo(Nodo nodo) {
        if (buscarNodoPorId(nodo.getId()) != null) {
            return false;
        }
        return nodos.add(nodo);
    }
    
    public boolean agregarArista(Arista arista) {
        if (!nodos.contains(arista.getOrigen()) || !nodos.contains(arista.getDestino())) {
            return false;
        }
        
        if (arista.getOrigen().equals(arista.getDestino())) {
            return false;
        }
        
        for (Arista a : aristas) {
            if (a.getOrigen().equals(arista.getOrigen()) && 
                a.getDestino().equals(arista.getDestino())) {
                return false;
            }
            
            if (!esDirigido && 
                a.getOrigen().equals(arista.getDestino()) && 
                a.getDestino().equals(arista.getOrigen())) {
                return false;
            }
        }
        
        return aristas.add(arista);
    }
    
    public Nodo buscarNodoPorId(String id) {
        for (Nodo nodo : nodos) {
            if (nodo.getId().equals(id)) {
                return nodo;
            }
        }
        return null;
    }
    
    public List<Nodo> getVecinos(Nodo nodo) {
        List<Nodo> vecinos = new ArrayList<>();
        
        for (Arista arista : aristas) {
            if (arista.getOrigen().equals(nodo)) {
                vecinos.add(arista.getDestino());
            }
            
            if (!esDirigido && arista.getDestino().equals(nodo)) {
                vecinos.add(arista.getOrigen());
            }
        }
        
        return vecinos;
    }
    
    public List<Nodo> getNodos() {
        return new ArrayList<>(nodos);
    }
    
    public List<Arista> getAristas() {
        return new ArrayList<>(aristas);
    }
    
    public int getNumNodos() {
        return nodos.size();
    }
    
    public int getNumAristas() {
        return aristas.size();
    }
    
    public boolean esDirigido() {
        return esDirigido;
    }
    
    public void resetNodos() {
        for (Nodo nodo : nodos) {
            nodo.reset();
        }
    }
    
    public String toJSON() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"esDirigido\": ").append(esDirigido).append(",\n");
        sb.append("  \"nodos\": [\n");
        
        for (int i = 0; i < nodos.size(); i++) {
            Nodo n = nodos.get(i);
            sb.append("    {\"id\": \"").append(n.getId())
              .append("\", \"etiqueta\": \"").append(n.getEtiqueta()).append("\"}");
            if (i < nodos.size() - 1) sb.append(",");
            sb.append("\n");
        }
        
        sb.append("  ],\n");
        sb.append("  \"aristas\": [\n");
        
        for (int i = 0; i < aristas.size(); i++) {
            Arista a = aristas.get(i);
            sb.append("    {\"origen\": \"").append(a.getOrigen().getId())
              .append("\", \"destino\": \"").append(a.getDestino().getId())
              .append("\"}");
            if (i < aristas.size() - 1) sb.append(",");
            sb.append("\n");
        }
        
        sb.append("  ]\n");
        sb.append("}");
        
        return sb.toString();
    }
}