package com.mycompany.farma;

import java.time.LocalDateTime;
import java.util.List;

public class Pedido {

    private int           id;
    private int           distribuidorId;
    private String        distribuidorNombre;
    private LocalDateTime fechaPedido;
    private String        estado;
    private String        sucursales;
    private String        medicamentosResumen; // para mostrar en tabla principal

    public Pedido(int id, int distribuidorId, String distribuidorNombre,
                  LocalDateTime fechaPedido, String estado,
                  String sucursales, String medicamentosResumen) {
        this.id                  = id;
        this.distribuidorId      = distribuidorId;
        this.distribuidorNombre  = distribuidorNombre;
        this.fechaPedido         = fechaPedido;
        this.estado              = estado;
        this.sucursales          = sucursales;
        this.medicamentosResumen = medicamentosResumen;
    }

    public int           getId()                  { return id; }
    public int           getDistribuidorId()      { return distribuidorId; }
    public String        getDistribuidorNombre()  { return distribuidorNombre; }
    public LocalDateTime getFechaPedido()         { return fechaPedido; }
    public String        getEstado()              { return estado; }
    public String        getSucursales()          { return sucursales; }
    public String        getMedicamentosResumen() { return medicamentosResumen; }

    public void setId(int v)                      { this.id                  = v; }
    public void setDistribuidorId(int v)          { this.distribuidorId      = v; }
    public void setDistribuidorNombre(String v)   { this.distribuidorNombre  = v; }
    public void setFechaPedido(LocalDateTime v)   { this.fechaPedido         = v; }
    public void setEstado(String v)               { this.estado              = v; }
    public void setSucursales(String v)           { this.sucursales          = v; }
    public void setMedicamentosResumen(String v)  { this.medicamentosResumen = v; }
}