package com.example.listajaviergallegos;

public class Plato {

    //Añado el atributo id
    private int id;
    private String receta;
    private String tipo;
    //La imagen pasa de int a String
    private String imagen;

    //Mi constructor, añadiendo id también
    public Plato(int id,String receta, String tipo, String imagen) {
        this.id = id;
        this.receta = receta;
        this.tipo = tipo;
        this.imagen = imagen;
    }

    //Los getters
    public int getId() { return id; }
    public String getReceta() {
        return receta;
    }

    public String getTipo() {
        return tipo;
    }

    public String getImagen() {
        return imagen;
    }
}
