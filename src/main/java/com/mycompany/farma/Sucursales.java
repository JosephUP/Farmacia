package com.mycompany.farma;

public class Sucursales {

    private int    id;
    private String nombre;
    private String direccion; 

    // Constructor sucursales
    public Sucursales(int id, String nombre, String direccion) {
        this.id       = id;
        this.nombre   = nombre;
        this.direccion = direccion;
    }

    // Constructor distribuidores
    public Sucursales(int id, String nombre) {
        this(id, nombre, "");
    }

    public int    getId()        { return id; }
    public String getNombre()    { return nombre; }
    public String getDireccion() { return direccion; }

    public void setId(int id)               { this.id        = id; }
    public void setNombre(String nombre)    { this.nombre    = nombre; }
    public void setDireccion(String dir)    { this.direccion = dir; }
}