package buscadorrutasbfs.main.java.com.buscador.grafos.modelo.busqueda;

import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Grafo;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Ruta;
import java.util.ArrayList;
import java.util.List;

public abstract class Buscador {
    protected Grafo grafo;
    protected List<String> bitacora;
    
    public Buscador(Grafo grafo) {
        this.grafo = grafo;
        this.bitacora = new ArrayList<>();
    }
    
    public abstract Ruta buscarRuta(String origenId, String destinoId);
    
    public List<String> getExplicacionPasoAPaso() {
        return new ArrayList<>(bitacora);
    }
    
    protected void registrarPaso(String paso) {
        bitacora.add(paso);
    }
    
    protected void limpiarBitacora() {
        bitacora.clear();
    }
}