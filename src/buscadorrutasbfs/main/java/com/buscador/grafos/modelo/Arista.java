package buscadorrutasbfs.main.java.com.buscador.grafos.modelo;

public class Arista {
    private Nodo origen;
    private Nodo destino;
    private boolean esDirigida;
    
    public Arista(Nodo origen, Nodo destino, boolean esDirigida) {
        this.origen = origen;
        this.destino = destino;
        this.esDirigida = esDirigida;
    }
    
    public Nodo getOrigen() {
        return origen;
    }
    
    public Nodo getDestino() {
        return destino;
    }
    
    public boolean esDirigida() {
        return esDirigida;
    }
    
    @Override
    public String toString() {
        return origen.getEtiqueta() + " -- " + destino.getEtiqueta();
    }
}