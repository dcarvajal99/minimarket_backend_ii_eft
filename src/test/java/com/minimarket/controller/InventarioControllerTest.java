package com.minimarket.controller;

import com.minimarket.dto.InventarioDTO;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.hateoas.InventarioModelAssembler;
import com.minimarket.mapper.InventarioMapper;
import com.minimarket.service.InventarioService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de inventario (recurso HATEOAS). Se simula
 * InventarioService con Mockito (devuelve entidades) y se instancian de verdad el
 * mapper y el assembler (componentes puros) que se pasan al constructor. El
 * controlador convierte a DTO internamente, por lo que se verifica el DTO del
 * resultado y los enlaces HATEOAS. Los POST devuelven 201 Created. Como se usa
 * linkTo(methodOn(...)), en @BeforeEach se monta un contexto de request simulado.
 */
@ExtendWith(MockitoExtension.class)
class InventarioControllerTest {

    @Mock
    private InventarioService inventarioService;

    private InventarioController inventarioController;

    private Inventario inventario;
    private InventarioDTO inventarioDTO;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        InventarioMapper mapper = new InventarioMapper();
        InventarioModelAssembler assembler = new InventarioModelAssembler(mapper);
        inventarioController = new InventarioController(inventarioService, mapper, assembler);

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral 1L");

        Date fecha = new Date();
        inventario = new Inventario();
        inventario.setId(1L);
        inventario.setCantidad(20);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(fecha);
        inventario.setProducto(producto);

        inventarioDTO = new InventarioDTO();
        inventarioDTO.setProductoId(1L);
        inventarioDTO.setCantidad(20);
        inventarioDTO.setTipoMovimiento("Entrada");
        inventarioDTO.setFechaMovimiento(fecha);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarMovimientosDeInventario devuelve una coleccion HATEOAS con DTOs")
    void listarMovimientos_devuelveColeccion() {
        when(inventarioService.findAll()).thenReturn(List.of(inventario));

        CollectionModel<EntityModel<InventarioDTO>> resultado =
                inventarioController.listarMovimientosDeInventario();

        assertEquals(1, resultado.getContent().size());
        EntityModel<InventarioDTO> primero = resultado.getContent().iterator().next();
        assertEquals("Entrada", primero.getContent().getTipoMovimiento());
        assertTrue(resultado.getLink("self").isPresent());
        verify(inventarioService).findAll();
    }

    @Test
    @DisplayName("obtenerMovimientoPorId devuelve 200 OK con el DTO y enlaces cuando existe")
    void obtenerMovimiento_existente_devuelveOk() {
        when(inventarioService.findById(1L)).thenReturn(inventario);

        ResponseEntity<EntityModel<InventarioDTO>> respuesta =
                inventarioController.obtenerMovimientoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(20, respuesta.getBody().getContent().getCantidad());
        assertTrue(respuesta.getBody().getLink("self").isPresent());
        assertTrue(respuesta.getBody().getLink("inventario").isPresent());
    }

    @Test
    @DisplayName("obtenerMovimientoPorId devuelve 404 cuando no existe")
    void obtenerMovimiento_inexistente_devuelve404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<InventarioDTO>> respuesta =
                inventarioController.obtenerMovimientoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("registrarMovimiento devuelve 201 Created con el DTO creado y Location")
    void registrarMovimiento_devuelve201() {
        when(inventarioService.save(any(Inventario.class))).thenReturn(inventario);

        ResponseEntity<EntityModel<InventarioDTO>> respuesta =
                inventarioController.registrarMovimiento(inventarioDTO);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("Entrada", respuesta.getBody().getContent().getTipoMovimiento());
        assertNotNull(respuesta.getHeaders().getLocation());
        verify(inventarioService).save(any(Inventario.class));
    }

    @Test
    @DisplayName("actualizarMovimiento devuelve 200 OK cuando existe")
    void actualizarMovimiento_existente_devuelveOk() {
        when(inventarioService.findById(1L)).thenReturn(inventario);
        when(inventarioService.save(any(Inventario.class))).thenReturn(inventario);

        ResponseEntity<EntityModel<InventarioDTO>> respuesta =
                inventarioController.actualizarMovimiento(1L, inventarioDTO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(20, respuesta.getBody().getContent().getCantidad());
        verify(inventarioService).save(any(Inventario.class));
    }

    @Test
    @DisplayName("actualizarMovimiento devuelve 404 cuando no existe")
    void actualizarMovimiento_inexistente_devuelve404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<InventarioDTO>> respuesta =
                inventarioController.actualizarMovimiento(99L, inventarioDTO);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(inventarioService, never()).save(any(Inventario.class));
    }

    @Test
    @DisplayName("eliminarMovimiento devuelve 204 y elimina cuando existe")
    void eliminarMovimiento_existente_devuelve204() {
        when(inventarioService.findById(1L)).thenReturn(inventario);

        ResponseEntity<Void> respuesta = inventarioController.eliminarMovimiento(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(inventarioService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarMovimiento devuelve 404 y no elimina cuando no existe")
    void eliminarMovimiento_inexistente_devuelve404() {
        when(inventarioService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = inventarioController.eliminarMovimiento(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(inventarioService, never()).deleteById(anyLong());
    }
}
