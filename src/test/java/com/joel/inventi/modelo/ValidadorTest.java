package com.joel.inventi.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorTest {

    private final Validador validador = new Validador();

    private Equipo equipoValido() {
        Equipo e = new Equipo();
        e.setEtiqueta("EA-LAP-001");
        e.setTipo("Laptop");
        e.setMarca("Dell");
        e.setModelo("Latitude 5440");
        e.setNumeroSerie("ABC1234");
        e.setSistemaOperativo("Windows 11");
        e.setFechaCompra(LocalDate.now().minusYears(1));
        e.setFinGarantia(LocalDate.now().plusYears(2));
        return e;
    }

    @Test
    @DisplayName("Un equipo con todos sus datos es válido")
    void equipoValidoNoTieneErrores() {
        assertTrue(validador.validarEquipo(equipoValido()).isEmpty());
    }

    @Test
    @DisplayName("El número de serie es obligatorio")
    void serieObligatoria() {
        Equipo e = equipoValido();
        e.setNumeroSerie("  ");
        List<String> errores = validador.validarEquipo(e);
        assertTrue(errores.contains("El número de serie es obligatorio."));
    }

    @Test
    @DisplayName("La garantía no puede vencer antes de la compra")
    void garantiaAnteriorALaCompra() {
        Equipo e = equipoValido();
        e.setFinGarantia(e.getFechaCompra().minusDays(1));
        assertEquals(1, validador.validarEquipo(e).size());
    }

    @Test
    @DisplayName("La serie se normaliza a mayúsculas y sin espacios")
    void normalizaSerie() {
        assertEquals("ABC-123X", Validador.normalizarSerie(" abc-123 x "));
    }

    @Test
    @DisplayName("Un correo sin dominio no es válido")
    void correoInvalido() {
        Colaborador c = new Colaborador();
        c.setNombre("Ana López");
        c.setArea("Contabilidad");
        c.setCorreo("ana.lopez@");
        assertEquals(List.of("El correo no tiene un formato válido."), validador.validarColaborador(c));
    }
}
