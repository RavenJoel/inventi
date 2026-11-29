package com.joel.inventi.modelo;

/**
 * Roles del sistema: el administrador (soporte técnico) puede modificar;
 * consulta (jefe de TI) solo ve información y genera reportes.
 */
public enum Rol {
    ADMIN("Administrador"),
    CONSULTA("Consulta");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
