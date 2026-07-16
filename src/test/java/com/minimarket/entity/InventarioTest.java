package com.minimarket.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias de la entidad Inventario")
public class InventarioTest {

    @Test
    @DisplayName("El constructor vacio crea una instancia no nula")
    public void testConstructorVacio() {
        Inventario inventario = new Inventario();
        assertNotNull(inventario);
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        Producto producto = new Producto();
        producto.setNombre("Agua Mineral 1L");
        Date fecha = new Date();

        Inventario inventario = new Inventario();
        inventario.setId(1L);
        inventario.setProducto(producto);
        inventario.setCantidad(20);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(fecha);

        assertEquals(1L, inventario.getId());
        assertEquals(producto, inventario.getProducto());
        assertEquals(20, inventario.getCantidad());
        assertEquals("Entrada", inventario.getTipoMovimiento());
        assertEquals(fecha, inventario.getFechaMovimiento());
    }

    @Test
    @DisplayName("La relacion con Producto se asigna y recupera correctamente")
    public void testRelacionProducto() {
        Producto producto = new Producto();
        producto.setNombre("Leche 1L");

        Inventario inventario = new Inventario();
        inventario.setProducto(producto);

        assertNotNull(inventario.getProducto());
        assertEquals("Leche 1L", inventario.getProducto().getNombre());
    }

    @Test
    @DisplayName("equals: dos inventarios con mismo id son iguales")
    public void testEqualsMismaIdentidad() {
        Inventario i1 = new Inventario();
        i1.setId(1L);

        Inventario i2 = new Inventario();
        i2.setId(1L);

        assertEquals(i1, i2);
    }

    @Test
    @DisplayName("equals: dos inventarios con distinto id no son iguales")
    public void testEqualsDistintaIdentidad() {
        Inventario i1 = new Inventario();
        i1.setId(1L);

        Inventario i2 = new Inventario();
        i2.setId(2L);

        assertNotEquals(i1, i2);
    }

    @Test
    @DisplayName("equals: comparar con null y con otra clase devuelve false; consigo mismo true")
    public void testEqualsNullYOtraClase() {
        Inventario inventario = new Inventario();
        inventario.setId(1L);

        assertNotEquals(null, inventario);
        assertNotEquals("un string", inventario);
        assertEquals(inventario, inventario);
    }

    @Test
    @DisplayName("hashCode: dos inventarios iguales tienen el mismo hashCode")
    public void testHashCode() {
        Inventario i1 = new Inventario();
        i1.setId(1L);

        Inventario i2 = new Inventario();
        i2.setId(1L);

        assertEquals(i1.hashCode(), i2.hashCode());
    }

    @Test
    @DisplayName("toString: devuelve un String no nulo que contiene el tipo de movimiento")
    public void testToString() {
        Inventario inventario = new Inventario();
        inventario.setId(1L);
        inventario.setCantidad(20);
        inventario.setTipoMovimiento("Entrada");

        String texto = inventario.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("Entrada"));
        assertTrue(texto.contains("1"));
    }
}
