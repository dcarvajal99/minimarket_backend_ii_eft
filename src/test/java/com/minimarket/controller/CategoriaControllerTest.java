package com.minimarket.controller;

import com.minimarket.dto.CategoriaDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.mapper.CategoriaMapper;
import com.minimarket.service.CategoriaService;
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
 * Pruebas unitarias del controlador de categorias (recurso simple, sin HATEOAS).
 * Se simula CategoriaService con Mockito (devuelve entidades) y se instancia de
 * verdad el CategoriaMapper que se pasa al constructor. El controlador convierte
 * las entidades a DTO internamente, por lo que se verifica el DTO del resultado.
 * El POST devuelve 201 Created. Como el POST construye el Location con
 * ServletUriComponentsBuilder, en @BeforeEach se monta un contexto de request.
 */
@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaService categoriaService;

    private CategoriaController categoriaController;

    private Categoria categoria;
    private CategoriaDTO categoriaDTO;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        categoriaController = new CategoriaController(categoriaService, new CategoriaMapper());

        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        categoriaDTO = new CategoriaDTO();
        categoriaDTO.setNombre("Bebidas");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarCategorias devuelve la lista de DTOs entregada por el service")
    void listarCategorias_devuelveLista() {
        when(categoriaService.findAll()).thenReturn(List.of(categoria));

        List<CategoriaDTO> resultado = categoriaController.listarCategorias();

        assertEquals(1, resultado.size());
        assertEquals("Bebidas", resultado.get(0).getNombre());
        verify(categoriaService).findAll();
    }

    @Test
    @DisplayName("obtenerCategoriaPorId devuelve 200 OK con el DTO cuando existe")
    void obtenerCategoriaPorId_existente_devuelveOk() {
        when(categoriaService.findById(1L)).thenReturn(categoria);

        ResponseEntity<CategoriaDTO> respuesta = categoriaController.obtenerCategoriaPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("Bebidas", respuesta.getBody().getNombre());
    }

    @Test
    @DisplayName("obtenerCategoriaPorId devuelve 404 cuando la categoria no existe")
    void obtenerCategoriaPorId_inexistente_devuelve404() {
        when(categoriaService.findById(99L)).thenReturn(null);

        ResponseEntity<CategoriaDTO> respuesta = categoriaController.obtenerCategoriaPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarCategoria devuelve 201 Created con el DTO creado y Location")
    void guardarCategoria_devuelve201() {
        when(categoriaService.save(any(Categoria.class))).thenReturn(categoria);

        ResponseEntity<CategoriaDTO> respuesta = categoriaController.guardarCategoria(categoriaDTO);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("Bebidas", respuesta.getBody().getNombre());
        assertNotNull(respuesta.getHeaders().getLocation());
        verify(categoriaService).save(any(Categoria.class));
    }

    @Test
    @DisplayName("actualizarCategoria devuelve 200 OK cuando la categoria existe")
    void actualizarCategoria_existente_devuelveOk() {
        when(categoriaService.findById(1L)).thenReturn(categoria);
        when(categoriaService.save(any(Categoria.class))).thenReturn(categoria);

        ResponseEntity<CategoriaDTO> respuesta = categoriaController.actualizarCategoria(1L, categoriaDTO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("Bebidas", respuesta.getBody().getNombre());
        verify(categoriaService).save(any(Categoria.class));
    }

    @Test
    @DisplayName("actualizarCategoria devuelve 404 cuando la categoria no existe")
    void actualizarCategoria_inexistente_devuelve404() {
        when(categoriaService.findById(99L)).thenReturn(null);

        ResponseEntity<CategoriaDTO> respuesta = categoriaController.actualizarCategoria(99L, categoriaDTO);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(categoriaService, never()).save(any(Categoria.class));
    }

    @Test
    @DisplayName("eliminarCategoria devuelve 204 y elimina cuando la categoria existe")
    void eliminarCategoria_existente_devuelve204() {
        when(categoriaService.findById(1L)).thenReturn(categoria);

        ResponseEntity<Void> respuesta = categoriaController.eliminarCategoria(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(categoriaService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarCategoria devuelve 404 y no elimina cuando la categoria no existe")
    void eliminarCategoria_inexistente_devuelve404() {
        when(categoriaService.findById(99L)).thenReturn(null);

        ResponseEntity<Void> respuesta = categoriaController.eliminarCategoria(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(categoriaService, never()).deleteById(anyLong());
    }
}
