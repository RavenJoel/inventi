package com.joel.inventi.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReglasNegocioTest {

    private final ReglasNegocio reglas = new ReglasNegocio();

    @Test
    @DisplayName("Solo un equipo disponible se puede asignar")
    void soloDisponibleSeAsigna() {
        Equipo e = new Equipo();
        e.setEstado(EstadoEquipo.DISPONIBLE);
        assertTrue(reglas.puedeAsignarse(e));
        e.setEstado(EstadoEquipo.ASIGNADO);
        assertFalse(reglas.puedeAsignarse(e));
        e.setEstado(EstadoEquipo.EN_REPARACION);
        assertFalse(reglas.puedeAsignarse(e));
    }

    @Test
    @DisplayName("Al devolver con daño, el equipo queda en reparación")
    void devolucionConDanio() {
        assertEquals(EstadoEquipo.EN_REPARACION, reglas.estadoDespuesDeDevolucion(true));
        assertEquals(EstadoEquipo.DISPONIBLE, reglas.estadoDespuesDeDevolucion(false));
    }

    @Test
    @DisplayName("Garantía que vence en 10 días se avisa; una ya vencida no")
    void garantiaPorVencer() {
        LocalDate hoy = LocalDate.of(2026, 11, 28);
        Equipo e = new Equipo();
        e.setFinGarantia(hoy.plusDays(10));
        assertTrue(reglas.garantiaPorVencer(e, hoy, 30));
        e.setFinGarantia(hoy.minusDays(1));
        assertFalse(reglas.garantiaPorVencer(e, hoy, 30));
        e.setFinGarantia(hoy.plusDays(45));
        assertFalse(reglas.garantiaPorVencer(e, hoy, 30));
    }

    @Test
    @DisplayName("La cuenta se bloquea 15 minutos al quinto intento fallido")
    void bloqueoPorIntentos() {
        LocalDateTime ahora = LocalDateTime.of(2026, 11, 28, 22, 0);
        assertNull(reglas.bloqueoTrasIntentoFallido(4, ahora));
        LocalDateTime hasta = reglas.bloqueoTrasIntentoFallido(5, ahora);
        assertEquals(ahora.plusMinutes(15), hasta);
        Usuario u = new Usuario();
        u.setBloqueadoHasta(hasta);
        assertTrue(reglas.estaBloqueado(u, ahora.plusMinutes(5)));
        assertFalse(reglas.estaBloqueado(u, ahora.plusMinutes(16)));
    }
}
