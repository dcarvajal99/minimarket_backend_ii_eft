package com.minimarket.security;

import com.minimarket.security.model.LoginResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias del DTO LoginResponse")
public class LoginResponseTest {

    @Test
    @DisplayName("El constructor asigna token, username y roles correctamente")
    public void testConstructor() {
        List<String> roles = List.of("ROLE_ADMIN", "ROLE_USER");
        LoginResponse response = new LoginResponse("token123", "admin", roles);

        assertEquals("token123", response.getToken());
        assertEquals("admin", response.getUsername());
        assertEquals(2, response.getRoles().size());
        assertTrue(response.getRoles().contains("ROLE_ADMIN"));
    }

    @Test
    @DisplayName("El campo tipo por defecto es 'Bearer'")
    public void testTipoPorDefecto() {
        LoginResponse response = new LoginResponse("token123", "admin", List.of("ROLE_ADMIN"));
        assertEquals("Bearer", response.getTipo());
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        LoginResponse response = new LoginResponse("inicial", "userInicial", List.of("ROLE_INICIAL"));

        response.setToken("nuevoToken");
        response.setUsername("nuevoUser");
        response.setTipo("Custom");
        response.setRoles(List.of("ROLE_A", "ROLE_B"));

        assertEquals("nuevoToken", response.getToken());
        assertEquals("nuevoUser", response.getUsername());
        assertEquals("Custom", response.getTipo());
        assertEquals(2, response.getRoles().size());
        assertTrue(response.getRoles().contains("ROLE_A"));
        assertTrue(response.getRoles().contains("ROLE_B"));
    }
}
