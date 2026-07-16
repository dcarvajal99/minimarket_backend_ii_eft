package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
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
 * Pruebas unitarias del controlador de categorias. Se simula CategoriaService
 * con Mockito y se invocan directamente los metodos del controlador (sin levantar
 * el contexto Spring ni la seguridad) para verificar el ResponseEntity, el status
 * y ambas ramas de los if (encontrado / no encontrado).
 */
@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private CategoriaController categoriaController;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");
    }

    @Test
    @DisplayName("listarCategorias devuelve la lista entregada por el service")
    void listarCategorias_devuelveLista() {
        when(categoriaService.findAll()).thenReturn(List.of(categoria));

        List<Categoria> resultado = categoriaController.listarCategorias();

        assertEquals(1, resultado.size());
        assertEquals("Bebidas", resultado.get(0).getNombre());
        verify(categoriaService).findAll();
    }

    @Test
    @DisplayName("obtenerCategoriaPorId devuelve 200 OK con la categoria cuando existe")
    void obtenerCategoriaPorId_existente_devuelveOk() {
        when(categoriaService.findById(1L)).thenReturn(categoria);

        ResponseEntity<Categoria> respuesta = categoriaController.obtenerCategoriaPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(categoria, respuesta.getBody());
    }

    @Test
    @DisplayName("obtenerCategoriaPorId devuelve 404 cuando la categoria no existe")
    void obtenerCategoriaPorId_inexistente_devuelve404() {
        when(categoriaService.findById(99L)).thenReturn(null);

        ResponseEntity<Categoria> respuesta = categoriaController.obtenerCategoriaPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarCategoria delega en el service y devuelve la categoria creada")
    void guardarCategoria_delega() {
        when(categoriaService.save(categoria)).thenReturn(categoria);

        Categoria resultado = categoriaController.guardarCategoria(categoria);

        assertEquals(categoria, resultado);
        verify(categoriaService).save(categoria);
    }

    @Test
    @DisplayName("actualizarCategoria devuelve 200 OK cuando la categoria existe")
    void actualizarCategoria_existente_devuelveOk() {
        Categoria cambios = new Categoria();
        cambios.setNombre("Abarrotes");
        when(categoriaService.findById(1L)).thenReturn(categoria);
        when(categoriaService.save(cambios)).thenReturn(cambios);

        ResponseEntity<Categoria> respuesta = categoriaController.actualizarCategoria(1L, cambios);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1L, cambios.getId()); // el controlador fija el id en el cuerpo
        assertEquals(cambios, respuesta.getBody());
        verify(categoriaService).save(cambios);
    }

    @Test
    @DisplayName("actualizarCategoria devuelve 404 cuando la categoria no existe")
    void actualizarCategoria_inexistente_devuelve404() {
        Categoria cambios = new Categoria();
        cambios.setNombre("Abarrotes");
        when(categoriaService.findById(99L)).thenReturn(null);

        ResponseEntity<Categoria> respuesta = categoriaController.actualizarCategoria(99L, cambios);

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
