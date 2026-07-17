package com.minimarket.controller;

import com.minimarket.dto.VentaDTO;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.mapper.VentaMapper;
import com.minimarket.service.VentaService;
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

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de ventas (recurso simple, sin HATEOAS).
 * Solo expone listar, obtener por id y registrar (sin PUT/DELETE). Se simula
 * VentaService con Mockito (devuelve entidades) y se instancia de verdad el
 * VentaMapper que se pasa al constructor. El controlador convierte a DTO
 * internamente. El POST devuelve 201 Created; en @BeforeEach se monta un
 * contexto de request para construir el Location.
 */
@ExtendWith(MockitoExtension.class)
class VentaControllerTest {

    @Mock
    private VentaService ventaService;

    private VentaController ventaController;

    private Venta venta;
    private VentaDTO ventaDTO;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        ventaController = new VentaController(ventaService, new VentaMapper());

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cajero1");

        Date fecha = new Date();
        venta = new Venta();
        venta.setId(1L);
        venta.setFecha(fecha);
        venta.setUsuario(usuario);

        ventaDTO = new VentaDTO();
        ventaDTO.setUsuarioId(1L);
        ventaDTO.setFecha(fecha);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarVentas devuelve la lista de DTOs entregada por el service")
    void listarVentas_devuelveLista() {
        when(ventaService.findAll()).thenReturn(List.of(venta));

        List<VentaDTO> resultado = ventaController.listarVentas();

        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getUsuarioId());
        verify(ventaService).findAll();
    }

    @Test
    @DisplayName("obtenerVentaPorId devuelve 200 OK con el DTO cuando existe")
    void obtenerVentaPorId_existente_devuelveOk() {
        when(ventaService.findById(1L)).thenReturn(venta);

        ResponseEntity<VentaDTO> respuesta = ventaController.obtenerVentaPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1L, respuesta.getBody().getUsuarioId());
    }

    @Test
    @DisplayName("obtenerVentaPorId devuelve 404 cuando la venta no existe")
    void obtenerVentaPorId_inexistente_devuelve404() {
        when(ventaService.findById(99L)).thenReturn(null);

        ResponseEntity<VentaDTO> respuesta = ventaController.obtenerVentaPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarVenta devuelve 201 Created con el DTO creado y Location")
    void guardarVenta_devuelve201() {
        when(ventaService.save(any(Venta.class))).thenReturn(venta);

        ResponseEntity<VentaDTO> respuesta = ventaController.guardarVenta(ventaDTO);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals(1L, respuesta.getBody().getUsuarioId());
        assertNotNull(respuesta.getHeaders().getLocation());
        verify(ventaService).save(any(Venta.class));
    }
}
