package com.minimarket.service;

import com.minimarket.entity.Rol;
import com.minimarket.repository.RolRepository;
import com.minimarket.service.impl.RolServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio de rol. Se simula RolRepository con Mockito
 * para validar la busqueda por nombre de forma aislada, tanto en el caso en que
 * el rol existe como cuando no.
 */
@ExtendWith(MockitoExtension.class)
class RolServiceTest {

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private RolServiceImpl rolService;

    private Rol rol;

    @BeforeEach
    void setUp() {
        rol = new Rol(1L, "ROLE_ADMIN", null);
    }

    @Test
    @DisplayName("findByNombre retorna el rol cuando existe")
    void findByNombre_existente_retornaRol() {
        when(rolRepository.findByNombre("ROLE_ADMIN")).thenReturn(Optional.of(rol));

        Optional<Rol> resultado = rolService.findByNombre("ROLE_ADMIN");

        assertTrue(resultado.isPresent());
        assertEquals("ROLE_ADMIN", resultado.get().getNombre());
        verify(rolRepository).findByNombre("ROLE_ADMIN");
    }

    @Test
    @DisplayName("findByNombre retorna Optional vacio cuando el rol no existe")
    void findByNombre_inexistente_retornaVacio() {
        when(rolRepository.findByNombre("ROLE_FANTASMA")).thenReturn(Optional.empty());

        Optional<Rol> resultado = rolService.findByNombre("ROLE_FANTASMA");

        assertTrue(resultado.isEmpty());
        verify(rolRepository).findByNombre("ROLE_FANTASMA");
    }
}
