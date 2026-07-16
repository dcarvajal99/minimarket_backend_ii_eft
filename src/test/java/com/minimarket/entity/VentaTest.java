package com.minimarket.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias de la entidad Venta")
public class VentaTest {

    @Test
    @DisplayName("El constructor vacio crea una instancia no nula")
    public void testConstructorVacio() {
        Venta venta = new Venta();
        assertNotNull(venta);
    }

    @Test
    @DisplayName("Los getters y setters de todos los campos funcionan correctamente")
    public void testGettersYSetters() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cajero1");
        Date fecha = new Date();
        DetalleVenta detalle = new DetalleVenta();
        detalle.setCantidad(2);

        Venta venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(usuario);
        venta.setFecha(fecha);
        venta.setDetalles(List.of(detalle));

        assertEquals(1L, venta.getId());
        assertEquals(usuario, venta.getUsuario());
        assertEquals(fecha, venta.getFecha());
        assertEquals(1, venta.getDetalles().size());
    }

    @Test
    @DisplayName("Las relaciones con Usuario y la lista de DetalleVenta se asignan y recuperan")
    public void testRelaciones() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cajero1");
        DetalleVenta d1 = new DetalleVenta();
        d1.setCantidad(1);
        DetalleVenta d2 = new DetalleVenta();
        d2.setCantidad(2);

        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setDetalles(List.of(d1, d2));

        assertEquals("cajero1", venta.getUsuario().getUsername());
        assertEquals(2, venta.getDetalles().size());
    }

    @Test
    @DisplayName("equals: dos ventas con mismo id son iguales")
    public void testEqualsMismaIdentidad() {
        Venta v1 = new Venta();
        v1.setId(1L);

        Venta v2 = new Venta();
        v2.setId(1L);

        assertEquals(v1, v2);
    }

    @Test
    @DisplayName("equals: dos ventas con distinto id no son iguales")
    public void testEqualsDistintaIdentidad() {
        Venta v1 = new Venta();
        v1.setId(1L);

        Venta v2 = new Venta();
        v2.setId(2L);

        assertNotEquals(v1, v2);
    }

    @Test
    @DisplayName("equals: comparar con null y con otra clase devuelve false; consigo mismo true")
    public void testEqualsNullYOtraClase() {
        Venta venta = new Venta();
        venta.setId(1L);

        assertNotEquals(null, venta);
        assertNotEquals("un string", venta);
        assertEquals(venta, venta);
    }

    @Test
    @DisplayName("hashCode: dos ventas iguales tienen el mismo hashCode")
    public void testHashCode() {
        Venta v1 = new Venta();
        v1.setId(1L);

        Venta v2 = new Venta();
        v2.setId(1L);

        assertEquals(v1.hashCode(), v2.hashCode());
    }

    @Test
    @DisplayName("toString: devuelve un String no nulo que contiene el id")
    public void testToString() {
        Venta venta = new Venta();
        venta.setId(1L);
        venta.setFecha(new Date());

        String texto = venta.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("1"));
        assertTrue(texto.contains("Venta"));
    }
}
