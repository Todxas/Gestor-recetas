package org.example;

public class Configuracion {
    String seleccion;
    int nrecetas;

    public Configuracion() {

    }
    public String getSeleccion() {
        return seleccion;
    }
    public void setSeleccion(String seleccion) {
        this.seleccion = seleccion;
    }
    public int getNrecetas() {
        return nrecetas;
    }
    public void setNrecetas(int nrecetas) {
        this.nrecetas = nrecetas;
    }

    @Override
    public String toString() {
        return "ultima accion seleccionada: " + seleccion + ", numero de recetas: " + nrecetas;
    }
}