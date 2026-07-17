package com.minimarket.controller;

import com.minimarket.dto.CarritoDTO;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.hateoas.CarritoModelAssembler;
import com.minimarket.mapper.CarritoMapper;
import com.minimarket.service.CarritoService;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador del carrito (recurso HATEOAS). Se simula
 * CarritoService con Mockito (devuelve entidades) y se instancian de verdad el
 * mapper y el assembler (componentes puros) que se pasan al constructor. El
 * controlador convierte a DTO internamente, por lo que se verifica el DTO del
 * resultado y los enlaces HATEOAS. Los POST devuelven 201 Created. Como se usa
 * linkTo(methodOn(...)), en @BeforeEach se monta un contexto de request simulado.
 */
@ExtendWith(MockitoExtension.class)
class CarritoControllerTest {

    @Mock
    private CarritoService carritoService;

    private CarritoController carritoController;

    private Carrito carrito;
    private CarritoDTO carritoDTO;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        CarritoMapper mapper = new CarritoMapper();
        CarritoModelAssembler assembler = new CarritoModelAssembler(mapper);
        carritoController = new CarritoController(carritoService, mapper, assembler);

        Usuario usuario = new Usuario();
        usuario.setId(4L);
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral 1L");

        carrito = new Carrito();
        carrito.setId(1L);
        carrito.setCantidad(3);
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);

        carritoDTO = new CarritoDTO();
        carritoDTO.setUsuarioId(4L);
        carritoDTO.setProductoId(1L);
        carritoDTO.setCantidad(3);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarCarrito devuelve una coleccion HATEOAS con DTOs")
    void listarCarrito_devuelveColeccion() {
        when(carritoService.findAll()).thenReturn(List.of(carrito));

        CollectionModel<EntityModel<CarritoDTO>> resultado = carritoController.listarCarrito();

        assertEquals(1, resultado.getContent().size());
        EntityModel<CarritoDTO> primero = resultado.getContent().iterator().next();
        assertEquals(3, primero.getContent().getCantidad());
        assertTrue(resultado.getLink("self").isPresent());
        verify(carritoService).findAll();
    }

    @Test
    @DisplayName("obtenerCarritoPorId devuelve 200 OK con el DTO y enlaces cuando existe")
    void obtenerCarrito_existente_devuelveOk() {
        when(carritoService.findById(1L)).thenReturn(carrito);

        ResponseEntity<EntityModel<CarritoDTO>> respuesta = carritoController.obtenerCarritoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(3, respuesta.getBody().getContent().getCantidad());
        assertTrue(respuesta.getBody().getLink("self").isPresent());
        assertTrue(respuesta.getBody().getLink("carrito").isPresent());
    }

    @Test
    @DisplayName("obtenerCarritoPorId devuelve 404 cuando no existe")
    void obtenerCarrito_inexistente_devuelve404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<CarritoDTO>> respuesta = carritoController.obtenerCarritoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("agregarProductoAlCarrito devuelve 201 Created con el DTO creado y Location")
    void agregarProductoAlCarrito_devuelve201() {
        when(carritoService.save(any(Carrito.class))).thenReturn(carrito);

        ResponseEntity<EntityModel<CarritoDTO>> respuesta =
                carritoController.agregarProductoAlCarrito(carritoDTO);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals(3, respuesta.getBody().getContent().getCantidad());
        assertNotNull(respuesta.getHeaders().getLocation());
        verify(carritoService).save(any(Carrito.class));
    }

    @Test
    @DisplayName("actualizarCarrito devuelve 200 OK cuando existe")
    void actualizarCarrito_existente_devuelveOk() {
        when(carritoService.findById(1L)).thenReturn(carrito);
        when(carritoService.save(any(Carrito.class))).thenReturn(carrito);

        ResponseEntity<EntityModel<CarritoDTO>> respuesta =
                carritoController.actualizarCarrito(1L, carritoDTO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(3, respuesta.getBody().getContent().getCantidad());
        verify(carritoService).save(any(Carrito.class));
    }

    @Test
    @DisplayName("actualizarCarrito devuelve 404 cuando no existe")
    void actualizarCarrito_inexistente_devuelve404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<CarritoDTO>> respuesta =
                carritoController.actualizarCarrito(99L, carritoDTO);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(carritoService, never()).save(any(Carrito.class));
    }

    @Test
    @DisplayName("eliminarProductoDelCarrito devuelve 204 y elimina cuando existe")
    void eliminarProductoDelCarrito_existente_devuelve204() {
        when(carritoService.findById(1L)).thenReturn(carrito);

        ResponseEntity<Void> respuesta = carritoController.eliminarProductoDelCarrito(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(carritoService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarProductoDelCarrito devuelve 404 y no elimina cuando no existe")
    void eliminarProductoDelCarrito_inexistente_devuelve404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = carritoController.eliminarProductoDelCarrito(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(carritoService, never()).deleteById(anyLong());
    }
}
