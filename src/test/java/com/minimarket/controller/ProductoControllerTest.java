package com.minimarket.controller;

import com.minimarket.dto.ProductoDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.hateoas.CategoriaSubrecursoAssembler;
import com.minimarket.hateoas.ProductoModelAssembler;
import com.minimarket.mapper.CategoriaMapper;
import com.minimarket.mapper.ProductoMapper;
import com.minimarket.service.ProductoService;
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
 * Pruebas unitarias del controlador de productos (recurso HATEOAS). Se simula
 * ProductoService con Mockito (devuelve entidades) y se instancian de verdad el
 * mapper y los assemblers (componentes puros) que se pasan al constructor del
 * controlador. El controlador convierte las entidades a DTO internamente, por lo
 * que se verifica el DTO del resultado y los enlaces HATEOAS. Los POST devuelven
 * 201 Created. Como se usa linkTo(methodOn(...)), en @BeforeEach se monta un
 * contexto de request simulado.
 */
@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    private ProductoController productoController;

    private Producto producto;
    private ProductoDTO productoDTO;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        ProductoMapper productoMapper = new ProductoMapper();
        ProductoModelAssembler assembler = new ProductoModelAssembler(productoMapper);
        CategoriaSubrecursoAssembler categoriaAssembler =
                new CategoriaSubrecursoAssembler(new CategoriaMapper());
        productoController = new ProductoController(
                productoService, productoMapper, assembler, categoriaAssembler);

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche 1L");
        producto.setPrecio(1200.0);
        producto.setStock(30);
        producto.setCategoria(categoria);

        productoDTO = new ProductoDTO();
        productoDTO.setNombre("Leche 1L");
        productoDTO.setPrecio(1200.0);
        productoDTO.setStock(30);
        productoDTO.setCategoriaId(1L);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarProductos devuelve una coleccion HATEOAS con los productos como DTO")
    void listarProductos_devuelveColeccion() {
        when(productoService.findAll()).thenReturn(List.of(producto));

        CollectionModel<EntityModel<ProductoDTO>> resultado = productoController.listarProductos();

        assertEquals(1, resultado.getContent().size());
        EntityModel<ProductoDTO> primero = resultado.getContent().iterator().next();
        assertEquals("Leche 1L", primero.getContent().getNombre());
        assertTrue(resultado.getLink("self").isPresent());
        verify(productoService).findAll();
    }

    @Test
    @DisplayName("obtenerProductoPorId devuelve 200 OK con el DTO y enlaces cuando existe")
    void obtenerProducto_existente_devuelveOk() {
        when(productoService.findById(1L)).thenReturn(producto);

        ResponseEntity<EntityModel<ProductoDTO>> respuesta = productoController.obtenerProductoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("Leche 1L", respuesta.getBody().getContent().getNombre());
        assertTrue(respuesta.getBody().getLink("self").isPresent());
        assertTrue(respuesta.getBody().getLink("productos").isPresent());
    }

    @Test
    @DisplayName("obtenerProductoPorId devuelve 404 cuando el producto no existe")
    void obtenerProducto_inexistente_devuelve404() {
        when(productoService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<ProductoDTO>> respuesta = productoController.obtenerProductoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarProducto devuelve 201 Created con el DTO creado y Location")
    void guardarProducto_devuelve201() {
        when(productoService.save(any(Producto.class))).thenReturn(producto);

        ResponseEntity<EntityModel<ProductoDTO>> respuesta = productoController.guardarProducto(productoDTO);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("Leche 1L", respuesta.getBody().getContent().getNombre());
        assertNotNull(respuesta.getHeaders().getLocation());
        verify(productoService).save(any(Producto.class));
    }

    @Test
    @DisplayName("actualizarProducto devuelve 200 OK cuando el producto existe")
    void actualizarProducto_existente_devuelveOk() {
        when(productoService.findById(1L)).thenReturn(producto);
        when(productoService.save(any(Producto.class))).thenReturn(producto);

        ResponseEntity<EntityModel<ProductoDTO>> respuesta =
                productoController.actualizarProducto(1L, productoDTO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("Leche 1L", respuesta.getBody().getContent().getNombre());
        verify(productoService).save(any(Producto.class));
    }

    @Test
    @DisplayName("actualizarProducto devuelve 404 cuando el producto no existe")
    void actualizarProducto_inexistente_devuelve404() {
        when(productoService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<ProductoDTO>> respuesta =
                productoController.actualizarProducto(99L, productoDTO);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(productoService, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("eliminarProducto devuelve 204 y elimina cuando el producto existe")
    void eliminarProducto_existente_devuelve204() {
        when(productoService.findById(1L)).thenReturn(producto);

        ResponseEntity<Void> respuesta = productoController.eliminarProducto(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(productoService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarProducto devuelve 404 y no elimina cuando el producto no existe")
    void eliminarProducto_inexistente_devuelve404() {
        when(productoService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = productoController.eliminarProducto(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(productoService, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("obtenerCategoriaDelProducto devuelve 200 OK con la categoria (subrecurso) cuando existe")
    void obtenerCategoriaDelProducto_existente_devuelveOk() {
        when(productoService.findById(1L)).thenReturn(producto);

        ResponseEntity<EntityModel<com.minimarket.dto.CategoriaDTO>> respuesta =
                productoController.obtenerCategoriaDelProducto(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("Bebidas", respuesta.getBody().getContent().getNombre());
        assertTrue(respuesta.getBody().getLink("producto").isPresent());
    }

    @Test
    @DisplayName("obtenerCategoriaDelProducto devuelve 404 cuando el producto no existe")
    void obtenerCategoriaDelProducto_inexistente_devuelve404() {
        when(productoService.findById(99L)).thenReturn(null);

        ResponseEntity<EntityModel<com.minimarket.dto.CategoriaDTO>> respuesta =
                productoController.obtenerCategoriaDelProducto(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }
}
