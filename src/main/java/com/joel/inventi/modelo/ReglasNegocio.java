package com.joel.inventi.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Reglas del negocio que no dependen de la base de datos, para poder probarlas con JUnit.
 */
public class ReglasNegocio {

    /** Intentos fallidos permitidos antes de bloquear la cuenta (RA-03). */
    public static final int MAX_INTENTOS = 5;
    /** Minutos que dura el bloqueo. */
    public static final int MINUTOS_BLOQUEO = 15;
    /** Días de anticipación para avisar que una garantía está por vencer (RF-14). */
    public static final int DIAS_AVISO_GARANTIA = 30;

    /** Un equipo solo se puede asignar si está disponible (RD-03). */
    public boolean puedeAsignarse(Equipo equipo) {
        return equipo != null && equipo.getEstado() == EstadoEquipo.DISPONIBLE;
    }

    /** Un equipo dado de baja ya no se puede modificar ni asignar. */
    public boolean puedeModificarse(Equipo equipo) {
        return equipo != null && equipo.getEstado() != EstadoEquipo.BAJA;
    }

    /** Estado en que queda el equipo después de una devolución, según cómo se recibió. */
    public EstadoEquipo estadoDespuesDeDevolucion(boolean requiereReparacion) {
        return requiereReparacion ? EstadoEquipo.EN_REPARACION : EstadoEquipo.DISPONIBLE;
    }

    /** La garantía vence en los próximos días indicados (y aún no ha vencido). */
    public boolean garantiaPorVencer(Equipo equipo, LocalDate hoy, int dias) {
        Long faltan = equipo.diasParaVencerGarantia(hoy);
        return faltan != null && faltan >= 0 && faltan <= dias;
    }

    public boolean estaBloqueado(Usuario usuario, LocalDateTime ahora) {
        return usuario.getBloqueadoHasta() != null && usuario.getBloqueadoHasta().isAfter(ahora);
    }

    /**
     * Calcula hasta cuándo queda bloqueada la cuenta después de un intento fallido.
     * Regresa null si todavía no llega al máximo de intentos.
     */
    public LocalDateTime bloqueoTrasIntentoFallido(int intentosFallidos, LocalDateTime ahora) {
        return intentosFallidos >= MAX_INTENTOS ? ahora.plusMinutes(MINUTOS_BLOQUEO) : null;
    }
}
