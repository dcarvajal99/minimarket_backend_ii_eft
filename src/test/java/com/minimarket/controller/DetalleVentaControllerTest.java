package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.service.DetalleVentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de detalle de ventas. Se simula
 * DetalleVentaService con Mockito y se invocan directamente los metodos del
 * controlador para cubrir el CRUD y ambas ramas de los if (encontrado / no
 * encontrado).
 */
@ExtendWith(MockitoExtension.class)
class DetalleVentaControllerTest {

    @Mock
    private DetalleVentaService detalleVentaService;

    @InjectMocks
    private DetalleVentaController detalleVentaController;

    private DetalleVenta detalle;

    @BeforeEach
    void setUp() {
        Venta venta = new Venta();
        venta.setId(1L);
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral 1L");

        detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(890.0);
    }

    @Test
    @DisplayName("listarDetalleVentas devuelve la lista entregada por el service")
    void listarDetalleVentas_devuelveLista() {
        when(detalleVentaService.findAll()).thenReturn(List.of(detalle));

        List<DetalleVenta> resultado = detalleVentaController.listarDetalleVentas();

        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getId());
        verify(detalleVentaService).findAll();
    }

    @Test
    @DisplayName("obtenerDetalleVentaPorId devuelve 200 OK con el detalle cuando existe")
    void obtenerDetalleVentaPorId_existente_devuelveOk() {
        when(detalleVentaService.findById(1L)).thenReturn(detalle);

        ResponseEntity<DetalleVenta> respuesta = detalleVentaController.obtenerDetalleVentaPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(detalle, respuesta.getBody());
    }

    @Test
    @DisplayName("obtenerDetalleVentaPorId devuelve 404 cuando el detalle no existe")
    void obtenerDetalleVentaPorId_inexistente_devuelve404() {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        ResponseEntity<DetalleVenta> respuesta = detalleVentaController.obtenerDetalleVentaPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarDetalleVenta delega en el service y devuelve el detalle registrado")
    void guardarDetalleVenta_delega() {
        when(detalleVentaService.save(detalle)).thenReturn(detalle);

        DetalleVenta resultado = detalleVentaController.guardarDetalleVenta(detalle);

        assertEquals(detalle, resultado);
        verify(detalleVentaService).save(detalle);
    }

    @Test
    @DisplayName("actualizarDetalleVenta devuelve 200 OK cuando el detalle existe")
    void actualizarDetalleVenta_existente_devuelveOk() {
        DetalleVenta cambios = new DetalleVenta();
        cambios.setCantidad(5);
        when(detalleVentaService.findById(1L)).thenReturn(detalle);
        when(detalleVentaService.save(cambios)).thenReturn(cambios);

        ResponseEntity<DetalleVenta> respuesta = detalleVentaController.actualizarDetalleVenta(1L, cambios);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1L, cambios.getId()); // el controlador fija el id en el cuerpo
        assertEquals(cambios, respuesta.getBody());
        verify(detalleVentaService).save(cambios);
    }

    @Test
    @DisplayName("actualizarDetalleVenta devuelve 404 cuando el detalle no existe")
    void actualizarDetalleVenta_inexistente_devuelve404() {
        DetalleVenta cambios = new DetalleVenta();
        when(detalleVentaService.findById(99L)).thenReturn(null);

        ResponseEntity<DetalleVenta> respuesta = detalleVentaController.actualizarDetalleVenta(99L, cambios);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(detalleVentaService, never()).save(any(DetalleVenta.class));
    }

    @Test
    @DisplayName("eliminarDetalleVenta devuelve 204 y elimina cuando el detalle existe")
    void eliminarDetalleVenta_existente_devuelve204() {
        when(detalleVentaService.findById(1L)).thenReturn(detalle);

        ResponseEntity<Void> respuesta = detalleVentaController.eliminarDetalleVenta(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(detalleVentaService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarDetalleVenta devuelve 404 y no elimina cuando el detalle no existe")
    void eliminarDetalleVenta_inexistente_devuelve404() {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = detalleVentaController.eliminarDetalleVenta(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(detalleVentaService, never()).deleteById(anyLong());
    }
}
