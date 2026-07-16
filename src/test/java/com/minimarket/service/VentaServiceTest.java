package com.minimarket.service;

import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio de venta. Se simula VentaRepository con Mockito
 * para validar la consulta general, por id, por usuario y el guardado de forma
 * aislada.
 */
@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Venta venta;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setId(7L);

        venta = new Venta();
        venta.setId(3L);
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
    }

    @Test
    @DisplayName("findAll retorna la lista entregada por el repositorio")
    void findAll_delega() {
        when(ventaRepository.findAll()).thenReturn(List.of(venta));

        List<Venta> resultado = ventaService.findAll();

        assertEquals(1, resultado.size());
        verify(ventaRepository).findAll();
    }

    @Test
    @DisplayName("findById retorna la venta cuando existe")
    void findById_existente_retornaVenta() {
        when(ventaRepository.findById(3L)).thenReturn(Optional.of(venta));

        Venta resultado = ventaService.findById(3L);

        assertNotNull(resultado);
        assertEquals(3L, resultado.getId());
        verify(ventaRepository).findById(3L);
    }

    @Test
    @DisplayName("findById retorna null cuando la venta no existe")
    void findById_inexistente_retornaNull() {
        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(ventaService.findById(99L));
        verify(ventaRepository).findById(99L);
    }

    @Test
    @DisplayName("save persiste la venta y la retorna")
    void save_delega() {
        when(ventaRepository.save(venta)).thenReturn(venta);

        Venta resultado = ventaService.save(venta);

        assertEquals(venta, resultado);
        verify(ventaRepository).save(venta);
    }

    @Test
    @DisplayName("findByUsuarioId delega en el repositorio")
    void findByUsuarioId_delega() {
        when(ventaRepository.findByUsuarioId(7L)).thenReturn(List.of(venta));

        List<Venta> resultado = ventaService.findByUsuarioId(7L);

        assertEquals(1, resultado.size());
        verify(ventaRepository).findByUsuarioId(7L);
    }
}
