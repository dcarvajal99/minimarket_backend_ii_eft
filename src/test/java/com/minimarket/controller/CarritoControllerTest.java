package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.service.CarritoService;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador del carrito. Se simula CarritoService con
 * Mockito y se invocan directamente los metodos del controlador. Como este
 * controlador construye enlaces HATEOAS con linkTo(methodOn(...)), en @BeforeEach
 * se monta un contexto de request simulado para que la generacion de enlaces
 * funcione sin levantar el contexto web completo.
 */
@ExtendWith(MockitoExtension.class)
class CarritoControllerTest {

    @Mock
    private CarritoService carritoService;

    @InjectMocks
    private CarritoController carritoController;

    private Carrito carrito;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cajero1");
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral 1L");

        carrito = new Carrito();
        carrito.setId(1L);
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(3);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarCarrito devuelve una coleccion HATEOAS con los items")
    void listarCarrito_devuelveColeccion() {
        when(carritoService.findAll()).thenReturn(List.of(carrito));

        CollectionModel<EntityModel<Carrito>> resultado = carritoController.listarCarrito();

        assertEquals(1, resultado.getContent().size());
        assertTrue(resultado.getLink("self").isPresent());
        verify(carritoService).findAll();
    }

    @Test
    @DisplayName("obtenerCarritoPorId devuelve 200 OK con enlaces HATEOAS cuando existe")
    void obtenerCarrito_existente_devuelveOk() {
        when(carritoService.findById(1L)).thenReturn(carrito);

        ResponseEntity<EntityModel<Carrito>> respuesta = carritoController.obtenerCarritoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(carrito, respuesta.getBody().getContent());
        assertTrue(respuesta.getBody().getLink("self").isPresent());
        assertTrue(respuesta.getBody().getLink("producto").isPresent());
    }

    @Test
    @DisplayName("obtenerCarritoPorId devuelve 404 cuando el item no existe")
    void obtenerCarrito_inexistente_devuelve404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<Carrito>> respuesta = carritoController.obtenerCarritoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("agregarProductoAlCarrito delega en el service y devuelve el modelo con enlaces")
    void agregarProducto_delega() {
        when(carritoService.save(carrito)).thenReturn(carrito);

        EntityModel<Carrito> resultado = carritoController.agregarProductoAlCarrito(carrito);

        assertEquals(carrito, resultado.getContent());
        assertTrue(resultado.getLink("self").isPresent());
        verify(carritoService).save(carrito);
    }

    @Test
    @DisplayName("agregarProductoAlCarrito sin producto no agrega el enlace producto")
    void agregarProducto_sinProducto_sinEnlaceProducto() {
        carrito.setProducto(null);
        when(carritoService.save(carrito)).thenReturn(carrito);

        EntityModel<Carrito> resultado = carritoController.agregarProductoAlCarrito(carrito);

        assertTrue(resultado.getLink("self").isPresent());
        assertFalse(resultado.getLink("producto").isPresent());
    }

    @Test
    @DisplayName("actualizarCarrito devuelve 200 OK cuando el item existe")
    void actualizarCarrito_existente_devuelveOk() {
        Carrito cambios = new Carrito();
        cambios.setCantidad(5);
        when(carritoService.findById(1L)).thenReturn(carrito);
        when(carritoService.save(cambios)).thenReturn(cambios);

        ResponseEntity<EntityModel<Carrito>> respuesta = carritoController.actualizarCarrito(1L, cambios);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1L, cambios.getId()); // el controlador fija el id en el cuerpo
        assertNotNull(respuesta.getBody());
        assertEquals(cambios, respuesta.getBody().getContent());
        verify(carritoService).save(cambios);
    }

    @Test
    @DisplayName("actualizarCarrito devuelve 404 cuando el item no existe")
    void actualizarCarrito_inexistente_devuelve404() {
        Carrito cambios = new Carrito();
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<Carrito>> respuesta = carritoController.actualizarCarrito(99L, cambios);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(carritoService, never()).save(any(Carrito.class));
    }

    @Test
    @DisplayName("eliminarProductoDelCarrito devuelve 204 y elimina cuando el item existe")
    void eliminarProducto_existente_devuelve204() {
        when(carritoService.findById(1L)).thenReturn(carrito);

        ResponseEntity<Void> respuesta = carritoController.eliminarProductoDelCarrito(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(carritoService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarProductoDelCarrito devuelve 404 y no elimina cuando el item no existe")
    void eliminarProducto_inexistente_devuelve404() {
        when(carritoService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = carritoController.eliminarProductoDelCarrito(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(carritoService, never()).deleteById(anyLong());
    }
}
