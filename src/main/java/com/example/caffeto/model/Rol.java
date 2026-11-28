package com.example.caffeto.model;

/** Roles del sistema. Spring Security los usa con el prefijo ROLE_ (ROLE_ADMIN, ROLE_CAJERO). */
public enum Rol {
    ADMIN("Administrador"),
    CAJERO("Cajero"),
    MESERO("Mesero"),
    COCINERO("Cocinero");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
