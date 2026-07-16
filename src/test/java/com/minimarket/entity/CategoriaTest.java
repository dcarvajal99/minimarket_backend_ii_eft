package com.minimarket.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias de la entidad Categoria")
public class CategoriaTest {

    @Test
    @DisplayName("El constructor vacio crea una instancia no nula")
    public void testConstructorVacio() {
        Categoria categoria = new Categoria();
        assertNotNull(categoria);
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        Producto producto = new Producto();
        producto.setNombre("Agua Mineral 1L");

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");
        categoria.setProductos(List.of(producto));

        assertEquals(1L, categoria.getId());
        assertEquals("Bebidas", categoria.getNombre());
        assertEquals(1, categoria.getProductos().size());
        assertEquals("Agua Mineral 1L", categoria.getProductos().get(0).getNombre());
    }

    @Test
    @DisplayName("La relacion con la lista de Productos se asigna y recupera correctamente")
    public void testRelacionProductos() {
        Producto p1 = new Producto();
        p1.setNombre("Bebida Cola");
        Producto p2 = new Producto();
        p2.setNombre("Jugo Naranja");

        Categoria categoria = new Categoria();
        categoria.setProductos(List.of(p1, p2));

        assertNotNull(categoria.getProductos());
        assertEquals(2, categoria.getProductos().size());
    }

    @Test
    @DisplayName("equals: dos categorias con misma identidad son iguales")
    public void testEqualsMismaIdentidad() {
        Categoria c1 = new Categoria();
        c1.setId(1L);
        c1.setNombre("Bebidas");

        Categoria c2 = new Categoria();
        c2.setId(1L);
        c2.setNombre("Bebidas");

        assertEquals(c1, c2);
    }

    @Test
    @DisplayName("equals: dos categorias con distinta identidad no son iguales")
    public void testEqualsDistintaIdentidad() {
        Categoria c1 = new Categoria();
        c1.setId(1L);
        c1.setNombre("Bebidas");

        Categoria c2 = new Categoria();
        c2.setId(2L);
        c2.setNombre("Abarrotes");

        assertNotEquals(c1, c2);
    }

    @Test
    @DisplayName("equals: comparar con null y con otra clase devuelve false; consigo mismo true")
    public void testEqualsNullYOtraClase() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        assertNotEquals(null, categoria);
        assertNotEquals("un string", categoria);
        assertEquals(categoria, categoria);
    }

    @Test
    @DisplayName("hashCode: dos categorias iguales tienen el mismo hashCode")
    public void testHashCode() {
        Categoria c1 = new Categoria();
        c1.setId(1L);
        c1.setNombre("Bebidas");

        Categoria c2 = new Categoria();
        c2.setId(1L);
        c2.setNombre("Bebidas");

        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    @DisplayName("toString: devuelve un String no nulo que contiene el nombre")
    public void testToString() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        String texto = categoria.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("Bebidas"));
    }
}
