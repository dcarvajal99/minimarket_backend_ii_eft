package com.minimarket.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias de la entidad DetalleVenta")
public class DetalleVentaTest {

    @Test
    @DisplayName("El constructor vacio crea una instancia no nula")
    public void testConstructorVacio() {
        DetalleVenta detalle = new DetalleVenta();
        assertNotNull(detalle);
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        Venta venta = new Venta();
        venta.setId(10L);
        Producto producto = new Producto();
        producto.setNombre("Agua Mineral 1L");

        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(890.0);

        assertEquals(1L, detalle.getId());
        assertEquals(venta, detalle.getVenta());
        assertEquals(producto, detalle.getProducto());
        assertEquals(2, detalle.getCantidad());
        assertEquals(890.0, detalle.getPrecio());
    }

    @Test
    @DisplayName("Las relaciones con Venta y Producto se asignan y recuperan correctamente")
    public void testRelaciones() {
        Venta venta = new Venta();
        venta.setId(10L);
        Producto producto = new Producto();
        producto.setNombre("Leche 1L");

        DetalleVenta detalle = new DetalleVenta();
        detalle.setVenta(venta);
        detalle.setProducto(producto);

        assertNotNull(detalle.getVenta());
        assertEquals(10L, detalle.getVenta().getId());
        assertNotNull(detalle.getProducto());
        assertEquals("Leche 1L", detalle.getProducto().getNombre());
    }

    @Test
    @DisplayName("equals: dos detalles con mismo id son iguales")
    public void testEqualsMismaIdentidad() {
        DetalleVenta d1 = new DetalleVenta();
        d1.setId(1L);

        DetalleVenta d2 = new DetalleVenta();
        d2.setId(1L);

        assertEquals(d1, d2);
    }

    @Test
    @DisplayName("equals: dos detalles con distinto id no son iguales")
    public void testEqualsDistintaIdentidad() {
        DetalleVenta d1 = new DetalleVenta();
        d1.setId(1L);

        DetalleVenta d2 = new DetalleVenta();
        d2.setId(2L);

        assertNotEquals(d1, d2);
    }

    @Test
    @DisplayName("equals: comparar con null y con otra clase devuelve false; consigo mismo true")
    public void testEqualsNullYOtraClase() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);

        assertNotEquals(null, detalle);
        assertNotEquals("un string", detalle);
        assertEquals(detalle, detalle);
    }

    @Test
    @DisplayName("hashCode: dos detalles iguales tienen el mismo hashCode")
    public void testHashCode() {
        DetalleVenta d1 = new DetalleVenta();
        d1.setId(1L);

        DetalleVenta d2 = new DetalleVenta();
        d2.setId(1L);

        assertEquals(d1.hashCode(), d2.hashCode());
    }

    @Test
    @DisplayName("toString: devuelve un String no nulo que contiene el id y el precio")
    public void testToString() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setCantidad(2);
        detalle.setPrecio(890.0);

        String texto = detalle.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("1"));
        assertTrue(texto.contains("890"));
    }
}
