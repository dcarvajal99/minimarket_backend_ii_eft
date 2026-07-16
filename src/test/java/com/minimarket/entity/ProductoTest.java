package com.minimarket.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias de la entidad Producto")
public class ProductoTest {

    @Test
    @DisplayName("El constructor vacio crea una instancia no nula")
    public void testConstructorVacio() {
        Producto producto = new Producto();
        assertNotNull(producto);
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        Categoria categoria = new Categoria();
        categoria.setId(5L);
        categoria.setNombre("Bebidas");

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral 1L");
        producto.setPrecio(890.0);
        producto.setStock(50);
        producto.setCategoria(categoria);

        assertEquals(1L, producto.getId());
        assertEquals("Agua Mineral 1L", producto.getNombre());
        assertEquals(890.0, producto.getPrecio());
        assertEquals(50, producto.getStock());
        assertEquals(categoria, producto.getCategoria());
    }

    @Test
    @DisplayName("La relacion con Categoria se asigna y recupera correctamente")
    public void testRelacionCategoria() {
        Categoria categoria = new Categoria();
        categoria.setNombre("Abarrotes");

        Producto producto = new Producto();
        producto.setCategoria(categoria);

        assertNotNull(producto.getCategoria());
        assertEquals("Abarrotes", producto.getCategoria().getNombre());
    }

    @Test
    @DisplayName("equals: dos productos con misma identidad son iguales")
    public void testEqualsMismaIdentidad() {
        Producto p1 = new Producto();
        p1.setId(1L);
        p1.setNombre("Pan");

        Producto p2 = new Producto();
        p2.setId(1L);
        p2.setNombre("Pan");

        assertEquals(p1, p2);
    }

    @Test
    @DisplayName("equals: dos productos con distinta identidad no son iguales")
    public void testEqualsDistintaIdentidad() {
        Producto p1 = new Producto();
        p1.setId(1L);
        p1.setNombre("Pan");

        Producto p2 = new Producto();
        p2.setId(2L);
        p2.setNombre("Leche");

        assertNotEquals(p1, p2);
    }

    @Test
    @DisplayName("equals: comparar con null y con otra clase devuelve false; consigo mismo true")
    public void testEqualsNullYOtraClase() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Pan");

        assertNotEquals(null, producto);
        assertNotEquals("un string", producto);
        assertEquals(producto, producto);
    }

    @Test
    @DisplayName("hashCode: dos productos iguales tienen el mismo hashCode")
    public void testHashCode() {
        Producto p1 = new Producto();
        p1.setId(1L);
        p1.setNombre("Pan");

        Producto p2 = new Producto();
        p2.setId(1L);
        p2.setNombre("Pan");

        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    @DisplayName("toString: devuelve un String no nulo que contiene el nombre")
    public void testToString() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral 1L");

        String texto = producto.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("Agua Mineral 1L"));
        assertTrue(texto.contains("1"));
    }
}
