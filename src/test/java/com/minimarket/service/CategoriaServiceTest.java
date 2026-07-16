package com.minimarket.service;

import com.minimarket.entity.Categoria;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.service.impl.CategoriaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio de categoria. Se simula CategoriaRepository con
 * Mockito para validar que cada metodo del CRUD delega correctamente en el
 * repositorio de forma aislada.
 */
@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");
    }

    @Test
    @DisplayName("findAll retorna la lista entregada por el repositorio")
    void findAll_delega() {
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));

        List<Categoria> resultado = categoriaService.findAll();

        assertEquals(1, resultado.size());
        assertEquals("Bebidas", resultado.get(0).getNombre());
        verify(categoriaRepository).findAll();
    }

    @Test
    @DisplayName("findById retorna la categoria cuando existe")
    void findById_existente_retornaCategoria() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        Categoria resultado = categoriaService.findById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(categoriaRepository).findById(1L);
    }

    @Test
    @DisplayName("findById retorna null cuando la categoria no existe")
    void findById_inexistente_retornaNull() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(categoriaService.findById(99L));
        verify(categoriaRepository).findById(99L);
    }

    @Test
    @DisplayName("save persiste la categoria y la retorna")
    void save_delega() {
        when(categoriaRepository.save(categoria)).thenReturn(categoria);

        Categoria resultado = categoriaService.save(categoria);

        assertEquals(categoria, resultado);
        verify(categoriaRepository).save(categoria);
    }

    @Test
    @DisplayName("deleteById delega la eliminacion en el repositorio")
    void deleteById_delega() {
        categoriaService.deleteById(1L);

        verify(categoriaRepository, times(1)).deleteById(1L);
    }
}
