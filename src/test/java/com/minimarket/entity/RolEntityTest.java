package com.minimarket.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias de la entidad Rol")
public class RolEntityTest {

    @Test
    @DisplayName("El constructor vacio crea una instancia no nula")
    public void testConstructorVacio() {
        Rol rol = new Rol();
        assertNotNull(rol);
    }

    @Test
    @DisplayName("El constructor de conveniencia con nombre asigna el nombre")
    public void testConstructorConNombre() {
        Rol rol = new Rol("ROLE_ADMIN");
        assertNotNull(rol);
        assertEquals("ROLE_ADMIN", rol.getNombre());
    }

    @Test
    @DisplayName("El constructor completo asigna id, nombre y usuarios")
    public void testConstructorCompleto() {
        Usuario usuario = new Usuario();
        usuario.setUsername("admin");
        Rol rol = new Rol(1L, "ROLE_ADMIN", Set.of(usuario));

        assertEquals(1L, rol.getId());
        assertEquals("ROLE_ADMIN", rol.getNombre());
        assertEquals(1, rol.getUsuarios().size());
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        Usuario usuario = new Usuario();
        usuario.setUsername("admin");

        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("ROLE_USER");
        rol.setUsuarios(Set.of(usuario));

        assertEquals(1L, rol.getId());
        assertEquals("ROLE_USER", rol.getNombre());
        assertEquals(1, rol.getUsuarios().size());
    }

    @Test
    @DisplayName("La relacion con el conjunto de Usuarios se asigna y recupera correctamente")
    public void testRelacionUsuarios() {
        Usuario u1 = new Usuario();
        u1.setUsername("admin");
        Usuario u2 = new Usuario();
        u2.setUsername("cajero");

        Rol rol = new Rol("ROLE_ADMIN");
        rol.setUsuarios(Set.of(u1, u2));

        assertNotNull(rol.getUsuarios());
        assertEquals(2, rol.getUsuarios().size());
    }

    @Test
    @DisplayName("equals: dos roles con misma identidad son iguales")
    public void testEqualsMismaIdentidad() {
        Rol r1 = new Rol(1L, "ROLE_ADMIN", null);
        Rol r2 = new Rol(1L, "ROLE_ADMIN", null);

        assertEquals(r1, r2);
    }

    @Test
    @DisplayName("equals: dos roles con distinta identidad no son iguales")
    public void testEqualsDistintaIdentidad() {
        Rol r1 = new Rol(1L, "ROLE_ADMIN", null);
        Rol r2 = new Rol(2L, "ROLE_USER", null);

        assertNotEquals(r1, r2);
    }

    @Test
    @DisplayName("equals: comparar con null y con otra clase devuelve false; consigo mismo true")
    public void testEqualsNullYOtraClase() {
        Rol rol = new Rol(1L, "ROLE_ADMIN", null);

        assertNotEquals(null, rol);
        assertNotEquals("un string", rol);
        assertEquals(rol, rol);
    }

    @Test
    @DisplayName("hashCode: dos roles iguales tienen el mismo hashCode")
    public void testHashCode() {
        Rol r1 = new Rol(1L, "ROLE_ADMIN", null);
        Rol r2 = new Rol(1L, "ROLE_ADMIN", null);

        assertEquals(r1.hashCode(), r2.hashCode());
    }

    @Test
    @DisplayName("toString: devuelve un String no nulo que contiene el nombre")
    public void testToString() {
        Rol rol = new Rol(1L, "ROLE_ADMIN", null);

        String texto = rol.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("ROLE_ADMIN"));
        assertTrue(texto.contains("1"));
    }
}
