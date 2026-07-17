package com.minimarket.controller;

import com.minimarket.dto.DetalleVentaDTO;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.mapper.DetalleVentaMapper;
import com.minimarket.service.DetalleVentaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de detalle de ventas (recurso simple, sin
 * HATEOAS). Se simula DetalleVentaService con Mockito (devuelve entidades) y se
 * instancia de verdad el DetalleVentaMapper que se pasa al constructor. El
 * controlador convierte a DTO internamente. El POST devuelve 201 Created; en
 * @BeforeEach se monta un contexto de request para construir el Location. Se
 * cubre el CRUD y ambas ramas de los if (encontrado / no encontrado).
 */
@ExtendWith(MockitoExtension.class)
class DetalleVentaControllerTest {

    @Mock
    private DetalleVentaService detalleVentaService;

    private DetalleVentaController detalleVentaController;

    private DetalleVenta detalleVenta;
    private DetalleVentaDTO detalleVentaDTO;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        detalleVentaController = new DetalleVentaController(
                detalleVentaService, new DetalleVentaMapper());

        Venta venta = new Venta();
        venta.setId(1L);
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche 1L");

        detalleVenta = new DetalleVenta();
        detalleVenta.setId(1L);
        detalleVenta.setCantidad(2);
        detalleVenta.setPrecio(890.0);
        detalleVenta.setVenta(venta);
        detalleVenta.setProducto(producto);

        detalleVentaDTO = new DetalleVentaDTO();
        detalleVentaDTO.setVentaId(1L);
        detalleVentaDTO.setProductoId(1L);
        detalleVentaDTO.setCantidad(2);
        detalleVentaDTO.setPrecio(890.0);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarDetalleVentas devuelve la lista de DTOs entregada por el service")
    void listarDetalleVentas_devuelveLista() {
        when(detalleVentaService.findAll()).thenReturn(List.of(detalleVenta));

        List<DetalleVentaDTO> resultado = detalleVentaController.listarDetalleVentas();

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getCantidad());
        verify(detalleVentaService).findAll();
    }

    @Test
    @DisplayName("obtenerDetalleVentaPorId devuelve 200 OK con el DTO cuando existe")
    void obtenerDetalleVentaPorId_existente_devuelveOk() {
        when(detalleVentaService.findById(1L)).thenReturn(detalleVenta);

        ResponseEntity<DetalleVentaDTO> respuesta = detalleVentaController.obtenerDetalleVentaPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(890.0, respuesta.getBody().getPrecio());
    }

    @Test
    @DisplayName("obtenerDetalleVentaPorId devuelve 404 cuando no existe")
    void obtenerDetalleVentaPorId_inexistente_devuelve404() {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        ResponseEntity<DetalleVentaDTO> respuesta = detalleVentaController.obtenerDetalleVentaPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarDetalleVenta devuelve 201 Created con el DTO creado y Location")
    void guardarDetalleVenta_devuelve201() {
        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalleVenta);

        ResponseEntity<DetalleVentaDTO> respuesta = detalleVentaController.guardarDetalleVenta(detalleVentaDTO);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals(2, respuesta.getBody().getCantidad());
        assertNotNull(respuesta.getHeaders().getLocation());
        verify(detalleVentaService).save(any(DetalleVenta.class));
    }

    @Test
    @DisplayName("actualizarDetalleVenta devuelve 200 OK cuando existe")
    void actualizarDetalleVenta_existente_devuelveOk() {
        when(detalleVentaService.findById(1L)).thenReturn(detalleVenta);
        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalleVenta);

        ResponseEntity<DetalleVentaDTO> respuesta =
                detalleVentaController.actualizarDetalleVenta(1L, detalleVentaDTO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(890.0, respuesta.getBody().getPrecio());
        verify(detalleVentaService).save(any(DetalleVenta.class));
    }

    @Test
    @DisplayName("actualizarDetalleVenta devuelve 404 cuando no existe")
    void actualizarDetalleVenta_inexistente_devuelve404() {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        ResponseEntity<DetalleVentaDTO> respuesta =
                detalleVentaController.actualizarDetalleVenta(99L, detalleVentaDTO);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(detalleVentaService, never()).save(any(DetalleVenta.class));
    }

    @Test
    @DisplayName("eliminarDetalleVenta devuelve 204 y elimina cuando existe")
    void eliminarDetalleVenta_existente_devuelve204() {
        when(detalleVentaService.findById(1L)).thenReturn(detalleVenta);

        ResponseEntity<Void> respuesta = detalleVentaController.eliminarDetalleVenta(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(detalleVentaService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarDetalleVenta devuelve 404 y no elimina cuando no existe")
    void eliminarDetalleVenta_inexistente_devuelve404() {
        when(detalleVentaService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = detalleVentaController.eliminarDetalleVenta(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(detalleVentaService, never()).deleteById(anyLong());
    }
}
