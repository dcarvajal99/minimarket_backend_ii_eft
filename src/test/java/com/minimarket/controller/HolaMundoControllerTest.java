package com.minimarket.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Prueba unitaria del endpoint publico de verificacion (health-check simple).
 */
class HolaMundoControllerTest {

    private final HolaMundoController controller = new HolaMundoController();

    @Test
    @DisplayName("El endpoint publico devuelve el saludo esperado")
    void holaMundo_devuelveSaludo() {
        assertEquals("¡Hola Mundo!", controller.holaMundo());
    }
}
