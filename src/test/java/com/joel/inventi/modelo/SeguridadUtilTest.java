package com.joel.inventi.modelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SeguridadUtilTest {

    private final SeguridadUtil seguridad = new SeguridadUtil();

    @Test
    @DisplayName("La contraseña correcta se verifica y una incorrecta no")
    void verificaContrasena() {
        String hash = seguridad.generarHash("Inventi#2026");
        assertTrue(seguridad.verificar("Inventi#2026", hash));
        assertFalse(seguridad.verificar("inventi#2026", hash));
    }

    @Test
    @DisplayName("La misma contraseña genera hashes distintos por la sal aleatoria")
    void salAleatoria() {
        assertNotEquals(seguridad.generarHash("misma"), seguridad.generarHash("misma"));
    }

    @Test
    @DisplayName("Un hash con formato incorrecto no se acepta")
    void hashMalFormado() {
        assertFalse(seguridad.verificar("algo", "no-es-un-hash"));
        assertFalse(seguridad.verificar(null, "1:2:3"));
    }
}
