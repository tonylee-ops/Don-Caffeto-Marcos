package com.example.caffeto.model;

/** Estado de preparación de un pedido. Lo cambian el cocinero (preparar, listo) y el mesero o cajero (entregar). */
public enum EstadoPedido {
    PENDIENTE("Pendiente", "bg-secondary"),
    EN_PREPARACION("En preparación", "bg-warning text-dark"),
    LISTO("Listo para entregar", "bg-success"),
    ENTREGADO("Entregado", "bg-dark");

    private final String etiqueta;
    private final String claseBadge;

    EstadoPedido(String etiqueta, String claseBadge) {
        this.etiqueta = etiqueta;
        this.claseBadge = claseBadge;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getClaseBadge() { return claseBadge; }
}
