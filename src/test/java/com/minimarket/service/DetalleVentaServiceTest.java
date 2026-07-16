package com.minimarket.service;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.service.impl.DetalleVentaServiceImpl;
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
 * Pruebas unitarias del servicio de detalle de venta. Se simula
 * DetalleVentaRepository con Mockito para validar el CRUD y la consulta por
 * venta de forma aislada.
 */
@ExtendWith(MockitoExtension.class)
class DetalleVentaServiceTest {

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @InjectMocks
    private DetalleVentaServiceImpl detalleVentaService;

    private DetalleVenta detalle;

    @BeforeEach
    void setUp() {
        detalle = new DetalleVenta();
        detalle.setId(5L);
        detalle.setCantidad(2);
        detalle.setPrecio(890.0);
    }

    @Test
    @DisplayName("findAll retorna la lista entregada por el repositorio")
    void findAll_delega() {
        when(detalleVentaRepository.findAll()).thenReturn(List.of(detalle));

        List<DetalleVenta> resultado = detalleVentaService.findAll();

        assertEquals(1, resultado.size());
        verify(detalleVentaRepository).findAll();
    }

    @Test
    @DisplayName("findById retorna el detalle cuando existe")
    void findById_existente_retornaDetalle() {
        when(detalleVentaRepository.findById(5L)).thenReturn(Optional.of(detalle));

        DetalleVenta resultado = detalleVentaService.findById(5L);

        assertNotNull(resultado);
        assertEquals(5L, resultado.getId());
        verify(detalleVentaRepository).findById(5L);
    }

    @Test
    @DisplayName("findById retorna null cuando el detalle no existe")
    void findById_inexistente_retornaNull() {
        when(detalleVentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(detalleVentaService.findById(99L));
        verify(detalleVentaRepository).findById(99L);
    }

    @Test
    @DisplayName("save persiste el detalle y lo retorna")
    void save_delega() {
        when(detalleVentaRepository.save(detalle)).thenReturn(detalle);

        DetalleVenta resultado = detalleVentaService.save(detalle);

        assertEquals(detalle, resultado);
        verify(detalleVentaRepository).save(detalle);
    }

    @Test
    @DisplayName("deleteById delega la eliminacion en el repositorio")
    void deleteById_delega() {
        detalleVentaService.deleteById(5L);

        verify(detalleVentaRepository, times(1)).deleteById(5L);
    }

    @Test
    @DisplayName("findByVentaId delega en el repositorio")
    void findByVentaId_delega() {
        when(detalleVentaRepository.findByVentaId(3L)).thenReturn(List.of(detalle));

        List<DetalleVenta> resultado = detalleVentaService.findByVentaId(3L);

        assertEquals(1, resultado.size());
        verify(detalleVentaRepository).findByVentaId(3L);
    }
}
