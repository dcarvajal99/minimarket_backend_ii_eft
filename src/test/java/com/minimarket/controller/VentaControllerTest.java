package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de ventas. Se simula VentaService con Mockito
 * y se invocan directamente los metodos del controlador para verificar el
 * ResponseEntity, el status y ambas ramas de obtenerVentaPorId.
 */
@ExtendWith(MockitoExtension.class)
class VentaControllerTest {

    @Mock
    private VentaService ventaService;

    @InjectMocks
    private VentaController ventaController;

    private Venta venta;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cajero1");

        venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
    }

    @Test
    @DisplayName("listarVentas devuelve la lista entregada por el service")
    void listarVentas_devuelveLista() {
        when(ventaService.findAll()).thenReturn(List.of(venta));

        List<Venta> resultado = ventaController.listarVentas();

        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getId());
        verify(ventaService).findAll();
    }

    @Test
    @DisplayName("obtenerVentaPorId devuelve 200 OK con la venta cuando existe")
    void obtenerVentaPorId_existente_devuelveOk() {
        when(ventaService.findById(1L)).thenReturn(venta);

        ResponseEntity<Venta> respuesta = ventaController.obtenerVentaPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(venta, respuesta.getBody());
    }

    @Test
    @DisplayName("obtenerVentaPorId devuelve 404 cuando la venta no existe")
    void obtenerVentaPorId_inexistente_devuelve404() {
        when(ventaService.findById(99L)).thenReturn(null);

        ResponseEntity<Venta> respuesta = ventaController.obtenerVentaPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarVenta delega en el service y devuelve la venta registrada")
    void guardarVenta_delega() {
        when(ventaService.save(venta)).thenReturn(venta);

        Venta resultado = ventaController.guardarVenta(venta);

        assertEquals(venta, resultado);
        verify(ventaService).save(venta);
    }
}
