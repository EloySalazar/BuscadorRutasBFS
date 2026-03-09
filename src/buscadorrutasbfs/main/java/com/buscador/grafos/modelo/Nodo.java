package buscadorrutasbfs.main.java.com.buscador.grafos.modelo;

public class Nodo {
    private String id;
    private String etiqueta;
    private int distancia;
    private Nodo predecesor;
    private boolean visitado;
    
    public Nodo(String id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
        this.distancia = -1;
        this.predecesor = null;
        this.visitado = false;
    }
    
    public String getId() {
        return id;
    }
    
    public String getEtiqueta() {
        return etiqueta;
    }
    
    public void setEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }
    
    public int getDistancia() {
        return distancia;
    }
    
    public void setDistancia(int distancia) {
        this.distancia = distancia;
    }
    
    public Nodo getPredecesor() {
        return predecesor;
    }
    
    public void setPredecesor(Nodo predecesor) {
        this.predecesor = predecesor;
    }
    
    public boolean isVisitado() {
        return visitado;
    }
    
    public void setVisitado(boolean visitado) {
        this.visitado = visitado;
    }
    
    public void reset() {
        this.distancia = -1;
        this.predecesor = null;
        this.visitado = false;
    }
    
    @Override
    public String toString() {
        return etiqueta;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Nodo nodo = (Nodo) obj;
        return id.equals(nodo.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}