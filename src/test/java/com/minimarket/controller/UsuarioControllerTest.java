package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.service.UsuarioService;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de usuarios. Se simula UsuarioService con
 * Mockito y se invocan directamente los metodos del controlador. El service
 * devuelve Optional en findById, por lo que se cubren las ramas present/empty.
 * Como el controlador construye enlaces HATEOAS con linkTo(methodOn(...)), en
 * @BeforeEach se monta un contexto de request simulado.
 */
@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");
        usuario.setPassword("clave123");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarUsuarios devuelve una coleccion HATEOAS con los usuarios")
    void listarUsuarios_devuelveColeccion() {
        when(usuarioService.findAll()).thenReturn(List.of(usuario));

        CollectionModel<EntityModel<Usuario>> resultado = usuarioController.listarUsuarios();

        assertEquals(1, resultado.getContent().size());
        assertTrue(resultado.getLink("self").isPresent());
        verify(usuarioService).findAll();
    }

    @Test
    @DisplayName("obtenerUsuarioPorId devuelve 200 OK con enlaces HATEOAS cuando existe")
    void obtenerUsuario_existente_devuelveOk() {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));

        ResponseEntity<EntityModel<Usuario>> respuesta = usuarioController.obtenerUsuarioPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(usuario, respuesta.getBody().getContent());
        assertTrue(respuesta.getBody().getLink("self").isPresent());
        assertTrue(respuesta.getBody().getLink("usuarios").isPresent());
    }

    @Test
    @DisplayName("obtenerUsuarioPorId devuelve 404 cuando el usuario no existe")
    void obtenerUsuario_inexistente_devuelve404() {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<EntityModel<Usuario>> respuesta = usuarioController.obtenerUsuarioPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarUsuario delega en registrar y devuelve el modelo con enlaces")
    void guardarUsuario_delega() {
        when(usuarioService.registrar(usuario)).thenReturn(usuario);

        EntityModel<Usuario> resultado = usuarioController.guardarUsuario(usuario);

        assertEquals(usuario, resultado.getContent());
        assertTrue(resultado.getLink("self").isPresent());
        verify(usuarioService).registrar(usuario);
    }

    @Test
    @DisplayName("actualizarUsuario devuelve 200 OK cuando el usuario existe")
    void actualizarUsuario_existente_devuelveOk() {
        Usuario cambios = new Usuario();
        cambios.setUsername("admin2");
        cambios.setPassword("nueva123");
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioService.save(cambios)).thenReturn(cambios);

        ResponseEntity<EntityModel<Usuario>> respuesta = usuarioController.actualizarUsuario(1L, cambios);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1L, cambios.getId()); // el controlador fija el id en el cuerpo
        assertNotNull(respuesta.getBody());
        assertEquals(cambios, respuesta.getBody().getContent());
        verify(usuarioService).save(cambios);
    }

    @Test
    @DisplayName("actualizarUsuario devuelve 404 cuando el usuario no existe")
    void actualizarUsuario_inexistente_devuelve404() {
        Usuario cambios = new Usuario();
        cambios.setUsername("admin2");
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<EntityModel<Usuario>> respuesta = usuarioController.actualizarUsuario(99L, cambios);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(usuarioService, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("eliminarUsuario devuelve 204 y elimina cuando el usuario existe")
    void eliminarUsuario_existente_devuelve204() {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));

        ResponseEntity<Void> respuesta = usuarioController.eliminarUsuario(1L);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(usuarioService).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarUsuario devuelve 404 y no elimina cuando el usuario no existe")
    void eliminarUsuario_inexistente_devuelve404() {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<Void> respuesta = usuarioController.eliminarUsuario(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        verify(usuarioService, never()).deleteById(anyLong());
    }
}
