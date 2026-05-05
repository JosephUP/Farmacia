package com.mycompany.farma;

public class Medicamentos {

    private int    id;
    private String nombre;
    private String tipo;

    public Medicamentos(int id, String nombre, String tipo) {
        this.id     = id;
        this.nombre = nombre;
        this.tipo   = tipo;
    }

    public int    getId()     { return id; }
    public String getNombre() { return nombre; }
    public String getTipo()   { return tipo; }

    public void setId(int id)          { this.id     = id; }
    public void setNombre(String n)    { this.nombre = n; }
    public void setTipo(String t)      { this.tipo   = t; }

    @Override
    public String toString() {
        return nombre;
    }
}