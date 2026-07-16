package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.service.InventarioService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de inventario. Se simula InventarioService
 * con Mockito y se invocan directamente los metodos del controlador. Como este
 * controlador construye enlaces HATEOAS con linkTo(methodOn(...)), en @BeforeEach
 * se monta un contexto de request simulado para que la generacion de enlaces
 * funcione sin levantar el contexto web completo.
 */
@ExtendWith(MockitoExtension.class)
class InventarioControllerTest {

    @Mock
    private InventarioService inventarioService;

    @InjectMocks
    private InventarioController inventarioController;

    private Inventario inventario;

    @BeforeEach
    void setUp() {
        // Contexto de request simulado para que linkTo(methodOn(...)) pueda
        // resolver las URLs base sin un servidor web real.
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral 1L");

        inventario = new Inventario();
        inventario.setId(1L);
        inventario.setProducto(producto);
        inventario.setCantidad(20);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(new Date());
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarMovimientosDeInventario devuelve una coleccion HATEOAS con los movimientos")
    void listarMovimientos_devuelveColeccion() {
        when(inventarioService.findAll()).thenReturn(List.of(inventario));

        CollectionModel<EntityModel<Inventario>> resultado =
                inventarioController.listarMovimientosDeInventario();

        assertEquals(1, resultado.getContent().size());
        assertTrue(resultado.getLink("self").isPresent());
        verify(inventarioService).findAll();
    }

    @Test
    @DisplayName("obtenerMovimientoPorId devuelve 200 OK con enlaces HATEOAS cuando existe")
    void obtenerMovimiento_existente_devuelveOk() {
        when(inventarioService.findById(1L)).thenReturn(inventario);

        ResponseEntity<EntityModel<Inventario>> respuesta =
                inventarioController.obtenerMovimientoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(inventario, respuesta.getBody().getContent());
        assertTrue(respuesta.getBody().getLink("self").isPresent());
        assertTrue(respuesta.getBody().getLink("producto").isPresent());
    }

    @Test
    @DisplayName("obtenerMovimientoPorId devuelve 404 cuando el movimiento no existe")
    void obtenerMovimiento_inexistente_devuelve404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<Inventario>> respuesta =
                inventarioController.obtenerMovimientoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("registrarMovimiento delega en el service y devuelve el modelo con enlaces")
    void registrarMovimiento_delega() {
        when(inventarioService.save(inventario)).thenReturn(inventario);

        EntityModel<Inventario> resultado = inventarioController.registrarMovimiento(inventario);

        assertEquals(inventario, resultado.getContent());
        assertTrue(resultado.getLink("self").isPresent());
        verify(inventarioService).save(inventario);
    }

    @Test
    @DisplayName("registrarMovimiento sin producto no agrega el enlace producto")
    void registrarMovimiento_sinProducto_sinEnlaceProducto() {
        inventario.setProducto(null);
        when(inventarioService.save(inventario)).thenReturn(inventario);

        EntityModel<Inventario> resultado = inventarioController.registrarMovimiento(inventario);

        assertTrue(resultado.getLink("self").isPresent());
        assertFalse(resultado.getLink("producto").isPresent());
    }

    @Test
    @DisplayName("actualizarMovimiento devuelve 200 OK cuando el movimiento existe")
    void actualizarMovimiento_existente_devuelveOk() {
        Inventario cambios = new Inventario();
        cambios.setCantidad(30);
        cambios.setTipoMovimiento("Salida");
        when(inventarioService.findById(1L)).thenReturn(inventario);
        when(inventarioService.save(cambios)).thenReturn(cambios);

        ResponseEntity<EntityModel<Inventario>> respuesta =
                inventarioController.actualizarMovimiento(1L, cambios);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1L, cambios.getId()); // el controlador fija el id en el cuerpo
        assertNotNull(respuesta.getBody());
        assertEquals(cambios, respuesta.getBody().getContent());
        verify(inventarioService).save(cambios);
    }

    @Test
    @DisplayName("actualizarMovimiento devuelve 404 cuando el movimiento no existe")
    void actualizarMovimiento_inexistente_devuelve404() {
        Inventario cambios = new Inventario();
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<Inventario>> respuesta =
                inventarioController.actualizarMovimiento(99L, cambios);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(inventarioService, never()).save(any(Inventario.class));
    }

    @Test
    @DisplayName("eliminarMovimiento devuelve 204 y elimina cuando el movimiento existe")
    void eliminarMovimiento_existente_devuelve204() {
        when(inventarioService.findById(1L)).thenReturn(inventario);

        ResponseEntity<Void> respuesta = inventarioController.eliminarMovimiento(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(inventarioService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarMovimiento devuelve 404 y no elimina cuando el movimiento no existe")
    void eliminarMovimiento_inexistente_devuelve404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = inventarioController.eliminarMovimiento(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(inventarioService, never()).deleteById(anyLong());
    }
}
