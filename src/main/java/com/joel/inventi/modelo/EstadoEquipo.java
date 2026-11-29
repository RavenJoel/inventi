package com.joel.inventi.modelo;

/**
 * Estados posibles de un equipo dentro del inventario.
 */
public enum EstadoEquipo {
    DISPONIBLE("Disponible", "success"),
    ASIGNADO("Asignado", "primary"),
    EN_REPARACION("En reparación", "warning"),
    BAJA("De baja", "secondary");

    private final String etiqueta;
    private final String color;

    EstadoEquipo(String etiqueta, String color) {
        this.etiqueta = etiqueta;
        this.color = color;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Color de Bootstrap con el que se pinta el estado en las vistas. */
    public String getColor() {
        return color;
    }

    public String getNombre() {
        return name();
    }

    /**
     * Convierte un texto libre (por ejemplo, el que viene del tablero de Monday) en un estado.
     * Si el texto no se reconoce, regresa DISPONIBLE.
     */
    public static EstadoEquipo desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return DISPONIBLE;
        }
        String t = TextoUtil.normalizar(texto);
        if (t.contains("asign") || t.contains("en uso") || t.contains("entregado")) {
            return ASIGNADO;
        }
        if (t.contains("repar") || t.contains("garantia") || t.contains("servicio")) {
            return EN_REPARACION;
        }
        if (t.contains("baja") || t.contains("descart") || t.contains("vendido")) {
            return BAJA;
        }
        for (EstadoEquipo e : values()) {
            if (e.name().equalsIgnoreCase(texto.trim())) {
                return e;
            }
        }
        return DISPONIBLE;
    }
}
