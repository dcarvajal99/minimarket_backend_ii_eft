package com.minimarket.security;

import com.minimarket.security.xss.XssSanitizer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Pruebas unitarias de la sanitizacion contra XSS (Cross-Site Scripting).
 *
 * <p>Verifican que el {@link XssSanitizer} (basado en jsoup con Safelist.none())
 * elimina cualquier etiqueta HTML o script de las entradas del usuario, dejando
 * solo texto plano. Esta proteccion integra la defensa contra vulnerabilidades
 * trabajada en la Experiencia 1 (Semanas 1 a 3).</p>
 */
class XssSanitizerTest {

    @Test
    @DisplayName("Elimina las etiquetas <script> dejando solo el texto")
    void limpia_scriptMalicioso() {
        String entrada = "<script>alert('x')</script>Cafe 250g";
        String limpio = XssSanitizer.clean(entrada);
        assertEquals("Cafe 250g", limpio);
        assertFalse(limpio.contains("<script>"));
    }

    @Test
    @DisplayName("Elimina cualquier etiqueta HTML (por ejemplo <b> o <img>)")
    void limpia_htmlArbitrario() {
        assertEquals("Producto", XssSanitizer.clean("<b>Producto</b>"));
        assertFalse(XssSanitizer.clean("<img src=x onerror=alert(1)>Bebida").contains("<img"));
    }

    @Test
    @DisplayName("Deja intacto el texto que no contiene HTML")
    void textoLimpio_seMantiene() {
        assertEquals("Agua Mineral 1L", XssSanitizer.clean("Agua Mineral 1L"));
    }

    @Test
    @DisplayName("Devuelve null si la entrada es null")
    void entradaNull_devuelveNull() {
        assertNull(XssSanitizer.clean(null));
    }
}
