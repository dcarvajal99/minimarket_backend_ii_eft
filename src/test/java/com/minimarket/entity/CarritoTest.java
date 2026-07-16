package com.minimarket.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias de la entidad Carrito")
public class CarritoTest {

    @Test
    @DisplayName("El constructor vacio crea una instancia no nula")
    public void testConstructorVacio() {
        Carrito carrito = new Carrito();
        assertNotNull(carrito);
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        Producto producto = new Producto();
        producto.setNombre("Agua Mineral 1L");

        Carrito carrito = new Carrito();
        carrito.setId(1L);
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(3);

        assertEquals(1L, carrito.getId());
        assertEquals(usuario, carrito.getUsuario());
        assertEquals(producto, carrito.getProducto());
        assertEquals(3, carrito.getCantidad());
    }

    @Test
    @DisplayName("Las relaciones con Usuario y Producto se asignan y recuperan correctamente")
    public void testRelaciones() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        Producto producto = new Producto();
        producto.setNombre("Leche 1L");

        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);

        assertNotNull(carrito.getUsuario());
        assertEquals("cliente1", carrito.getUsuario().getUsername());
        assertNotNull(carrito.getProducto());
        assertEquals("Leche 1L", carrito.getProducto().getNombre());
    }

    @Test
    @DisplayName("equals: dos carritos con mismo id son iguales")
    public void testEqualsMismaIdentidad() {
        Carrito c1 = new Carrito();
        c1.setId(1L);

        Carrito c2 = new Carrito();
        c2.setId(1L);

        assertEquals(c1, c2);
    }

    @Test
    @DisplayName("equals: dos carritos con distinto id no son iguales")
    public void testEqualsDistintaIdentidad() {
        Carrito c1 = new Carrito();
        c1.setId(1L);

        Carrito c2 = new Carrito();
        c2.setId(2L);

        assertNotEquals(c1, c2);
    }

    @Test
    @DisplayName("equals: comparar con null y con otra clase devuelve false; consigo mismo true")
    public void testEqualsNullYOtraClase() {
        Carrito carrito = new Carrito();
        carrito.setId(1L);

        assertNotEquals(null, carrito);
        assertNotEquals("un string", carrito);
        assertEquals(carrito, carrito);
    }

    @Test
    @DisplayName("hashCode: dos carritos iguales tienen el mismo hashCode")
    public void testHashCode() {
        Carrito c1 = new Carrito();
        c1.setId(1L);

        Carrito c2 = new Carrito();
        c2.setId(1L);

        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    @DisplayName("toString: devuelve un String no nulo que contiene el id")
    public void testToString() {
        Carrito carrito = new Carrito();
        carrito.setId(1L);
        carrito.setCantidad(3);

        String texto = carrito.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("1"));
        assertTrue(texto.contains("3"));
    }
}
