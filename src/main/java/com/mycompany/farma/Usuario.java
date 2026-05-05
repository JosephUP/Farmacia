package com.mycompany.farma;

public class Usuario {

    private int    id;
    private String nombre;
    private String correo;
    private String usuario;
    private int    sucursalId;
    private String sucursalNombre;

    public Usuario(int id, String nombre, String correo,
                   String usuario, int sucursalId, String sucursalNombre) {
        this.id             = id;
        this.nombre         = nombre;
        this.correo         = correo;
        this.usuario        = usuario;
        this.sucursalId     = sucursalId;
        this.sucursalNombre = sucursalNombre;
    }

    public int    getId()             { return id; }
    public String getNombre()         { return nombre; }
    public String getCorreo()         { return correo; }
    public String getUsuario()        { return usuario; }
    public int    getSucursalId()     { return sucursalId; }
    public String getSucursalNombre() { return sucursalNombre; }

    public void setId(int v)                  { this.id             = v; }
    public void setNombre(String v)           { this.nombre         = v; }
    public void setCorreo(String v)           { this.correo         = v; }
    public void setUsuario(String v)          { this.usuario        = v; }
    public void setSucursalId(int v)          { this.sucursalId     = v; }
    public void setSucursalNombre(String v)   { this.sucursalNombre = v; }
}