package com.mycompany.farma;

import javafx.beans.property.*;

public class ItemPedido {

    private final IntegerProperty    medicamentoId  = new SimpleIntegerProperty();
    private final StringProperty     medicamentoNombre = new SimpleStringProperty();
    private final IntegerProperty    cantidad       = new SimpleIntegerProperty();

    public ItemPedido(int medicamentoId, String medicamentoNombre, int cantidad) {
        this.medicamentoId.set(medicamentoId);
        this.medicamentoNombre.set(medicamentoNombre);
        this.cantidad.set(cantidad);
    }

    public int    getMedicamentoId()      { return medicamentoId.get(); }
    public String getMedicamentoNombre()  { return medicamentoNombre.get(); }
    public int    getCantidad()           { return cantidad.get(); }

    public void setMedicamentoId(int v)     { medicamentoId.set(v); }
    public void setMedicamentoNombre(String v){ medicamentoNombre.set(v); }
    public void setCantidad(int v)          { cantidad.set(v); }

    public IntegerProperty medicamentoIdProperty()      { return medicamentoId; }
    public StringProperty  medicamentoNombreProperty()  { return medicamentoNombre; }
    public IntegerProperty cantidadProperty()           { return cantidad; }
}