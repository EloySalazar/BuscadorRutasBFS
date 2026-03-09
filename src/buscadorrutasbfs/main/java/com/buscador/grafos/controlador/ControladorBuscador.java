package buscadorrutasbfs.main.java.com.buscador.grafos.controlador;



import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Grafo;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Nodo;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Arista;
import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.Ruta;

import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.busqueda.Buscador;


import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.busqueda.BFS;



import buscadorrutasbfs.main.java.com.buscador.grafos.modelo.util.Validador;


import buscadorrutasbfs.main.java.com.buscador.grafos.vista.VentanaPrincipal;


import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class ControladorBuscador {
    private VentanaPrincipal vista;
    private Grafo modelo;
    private Buscador buscador;
    private boolean rbDirigido = false;
    
    public ControladorBuscador(VentanaPrincipal vista) {
        this.vista = vista;
        this.modelo = new Grafo(false);
        this.buscador = new BFS(modelo);
    }
    
    public void setRbDirigido(boolean dirigido) {
        this.rbDirigido = dirigido;
    }
    
    public void manejarAgregarNodo(String id, String etiqueta) {
        if (!Validador.validarIdNodo(id)) {
            vista.mostrarError("Ingresa una etiqueta para el nodo");
            return;
        }
        
        Nodo nuevoNodo = new Nodo(id, etiqueta);
        boolean agregado = modelo.agregarNodo(nuevoNodo);
        
        if (agregado) {
            vista.agregarNodoAListas(id);
            vista.mostrarMensaje("Nodo " + id + " agregado");
            vista.actualizarVisualizacion(modelo);
        } else {
            vista.mostrarError("Ya existe un nodo con la etiqueta " + id);
        }
    }
    
    public void manejarAgregarArista(String origenId, String destinoId) {
        Nodo origen = modelo.buscarNodoPorId(origenId);
        Nodo destino = modelo.buscarNodoPorId(destinoId);
        
        if (origen == null || destino == null) {
            vista.mostrarError("Uno o ambos nodos no existen");
            return;
        }
        
        Arista nuevaArista = new Arista(origen, destino, modelo.esDirigido());
        boolean agregado = modelo.agregarArista(nuevaArista);
        
        if (agregado) {
            vista.mostrarMensaje("Conexión agregada");
            vista.actualizarVisualizacion(modelo);
        } else {
            vista.mostrarError("No se pudo agregar la conexión");
        }
    }
    
    public void manejarBuscar(String origenId, String destinoId) {
        if (!Validador.validarGrafoNoVacio(modelo)) {
            vista.mostrarError("El grafo está vacío");
            return;
        }
        
        if (!Validador.validarNodoExistente(modelo, origenId) ||
            !Validador.validarNodoExistente(modelo, destinoId)) {
            vista.mostrarError("Uno o ambos nodos no existen");
            return;
        }
        
        Ruta ruta = buscador.buscarRuta(origenId, destinoId);
        
        if (ruta.isEncontrada()) {
            vista.mostrarMensaje("✅ Ruta encontrada: " + ruta.toString());
            vista.resaltarRutaGrafico(ruta.getNodos());
        } else {
            vista.mostrarError("No hay ruta entre " + origenId + " y " + destinoId);
        }
    }
    
    public void manejarVisualizarPasoAPaso() {
        List<String> pasos = buscador.getExplicacionPasoAPaso();
        
        if (pasos.isEmpty()) {
            vista.mostrarError("No hay búsqueda previa");
            return;
        }
        
        vista.mostrarPasoAPaso(pasos);
    }
    
    public void manejarGuardar(String rutaArchivo) {
        if (modelo.getNumNodos() == 0) {
            vista.mostrarError("No hay grafo para guardar");
            return;
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(rutaArchivo))) {
            // Escribir tipo de grafo
            writer.println("TIPO=" + (modelo.esDirigido() ? "DIRIGIDO" : "NO_DIRIGIDO"));
            
            // Escribir número de nodos
            writer.println("NODOS=" + modelo.getNumNodos());
            
            // Escribir cada nodo
            for (Nodo nodo : modelo.getNodos()) {
                writer.println("NODO:" + nodo.getId() + ":" + nodo.getEtiqueta());
            }
            
            // Escribir número de aristas
            writer.println("ARISTAS=" + modelo.getNumAristas());
            
            // Escribir cada arista
            for (Arista arista : modelo.getAristas()) {
                writer.println("ARISTA:" + arista.getOrigen().getId() + ":" + arista.getDestino().getId());
            }
            
            vista.mostrarMensaje("Grafo guardado en " + rutaArchivo);
        } catch (Exception e) {
            vista.mostrarError("Error al guardar: " + e.getMessage());
        }
    }
    
    public void manejarCargar(String rutaArchivo) {
        try {
            List<String> lineas = Files.readAllLines(Paths.get(rutaArchivo));
            
            if (lineas.isEmpty()) {
                vista.mostrarError("Archivo vacío");
                return;
            }
            
            // Leer tipo de grafo
            String tipoLinea = lineas.get(0);
            boolean esDirigido = tipoLinea.contains("DIRIGIDO") && !tipoLinea.contains("NO_DIRIGIDO");
            
            Grafo nuevoGrafo = new Grafo(esDirigido);
            
            // Procesar cada línea
            for (String linea : lineas) {
                if (linea.startsWith("NODO:")) {
                    // Formato: NODO:id:etiqueta
                    String[] partes = linea.split(":", 3);
                    if (partes.length >= 3) {
                        String id = partes[1];
                        String etiqueta = partes[2];
                        nuevoGrafo.agregarNodo(new Nodo(id, etiqueta));
                    }
                } else if (linea.startsWith("ARISTA:")) {
                    // Formato: ARISTA:origen:destino
                    String[] partes = linea.split(":");
                    if (partes.length >= 3) {
                        String origenId = partes[1];
                        String destinoId = partes[2];
                        
                        Nodo origen = nuevoGrafo.buscarNodoPorId(origenId);
                        Nodo destino = nuevoGrafo.buscarNodoPorId(destinoId);
                        
                        if (origen != null && destino != null) {
                            nuevoGrafo.agregarArista(new Arista(origen, destino, esDirigido));
                        }
                    }
                }
            }
            
            // Reemplazar el modelo actual
            this.modelo = nuevoGrafo;
            this.buscador = new BFS(modelo);
            
            // Actualizar la vista
            vista.limpiarTodo();
            for (Nodo nodo : modelo.getNodos()) {
                vista.agregarNodoAListas(nodo.getId());
            }
            vista.actualizarVisualizacion(modelo);
            vista.mostrarMensaje("Grafo cargado correctamente");
            
        } catch (FileNotFoundException e) {
            vista.mostrarError("Archivo no encontrado");
        } catch (IOException e) {
            vista.mostrarError("Error al leer el archivo: " + e.getMessage());
        } catch (Exception e) {
            vista.mostrarError("Error al cargar: " + e.getMessage());
        }
    }
    
    public void manejarLimpiar() {
        modelo = new Grafo(rbDirigido);
        buscador = new BFS(modelo);
        vista.limpiarTodo();
        vista.mostrarMensaje("Nuevo grafo creado");
    }
    
    public void manejarCambiarTipoGrafo(boolean dirigido) {
        if (modelo.getNumNodos() > 0) {
            if (!vista.confirmarCambio("¿Cambiar tipo? Se perderán las conexiones")) {
                return;
            }
        }
        
        modelo = new Grafo(dirigido);
        buscador = new BFS(modelo);
        vista.limpiarTodo();
        vista.mostrarMensaje("Tipo cambiado a " + (dirigido ? "Dirigido" : "No Dirigido"));
    }
}