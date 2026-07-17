package com.minimarket.controller;

import com.minimarket.dto.UsuarioDTO;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.hateoas.UsuarioModelAssembler;
import com.minimarket.mapper.UsuarioMapper;
import com.minimarket.service.UsuarioService;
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
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del controlador de usuarios (recurso HATEOAS). Se simula
 * UsuarioService con Mockito (devuelve entidades; findById devuelve Optional,
 * cubriendo las ramas present/empty) y se instancian de verdad el mapper y el
 * assembler (componentes puros) que se pasan al constructor. El controlador
 * convierte a DTO internamente (sin exponer la contrasena), por lo que se
 * verifica el DTO del resultado y los enlaces HATEOAS. El POST delega en
 * registrar() y devuelve 201 Created. Como se usa linkTo(methodOn(...)), en
 * @BeforeEach se monta un contexto de request simulado.
 */
@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    private UsuarioController usuarioController;

    private Usuario usuario;
    private UsuarioDTO usuarioDTO;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));

        UsuarioMapper mapper = new UsuarioMapper();
        UsuarioModelAssembler assembler = new UsuarioModelAssembler(mapper);
        usuarioController = new UsuarioController(usuarioService, mapper, assembler);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");
        usuario.setPassword("clave123");
        usuario.setRoles(Set.of(new Rol("ROLE_ADMIN")));

        usuarioDTO = new UsuarioDTO();
        usuarioDTO.setUsername("admin");
        usuarioDTO.setPassword("clave123");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("listarUsuarios devuelve una coleccion HATEOAS con DTOs (sin contrasena)")
    void listarUsuarios_devuelveColeccion() {
        when(usuarioService.findAll()).thenReturn(List.of(usuario));

        CollectionModel<EntityModel<UsuarioDTO>> resultado = usuarioController.listarUsuarios();

        assertEquals(1, resultado.getContent().size());
        EntityModel<UsuarioDTO> primero = resultado.getContent().iterator().next();
        assertEquals("admin", primero.getContent().getUsername());
        assertNull(primero.getContent().getPassword());
        assertTrue(resultado.getLink("self").isPresent());
        verify(usuarioService).findAll();
    }

    @Test
    @DisplayName("obtenerUsuarioPorId devuelve 200 OK con el DTO y enlaces cuando existe")
    void obtenerUsuario_existente_devuelveOk() {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));

        ResponseEntity<EntityModel<UsuarioDTO>> respuesta = usuarioController.obtenerUsuarioPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("admin", respuesta.getBody().getContent().getUsername());
        assertTrue(respuesta.getBody().getLink("self").isPresent());
        assertTrue(respuesta.getBody().getLink("usuarios").isPresent());
    }

    @Test
    @DisplayName("obtenerUsuarioPorId devuelve 404 cuando el usuario no existe")
    void obtenerUsuario_inexistente_devuelve404() {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<EntityModel<UsuarioDTO>> respuesta = usuarioController.obtenerUsuarioPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    @DisplayName("guardarUsuario devuelve 201 Created delegando en registrar, con Location")
    void guardarUsuario_devuelve201() {
        when(usuarioService.registrar(any(Usuario.class))).thenReturn(usuario);

        ResponseEntity<EntityModel<UsuarioDTO>> respuesta = usuarioController.guardarUsuario(usuarioDTO);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("admin", respuesta.getBody().getContent().getUsername());
        assertNull(respuesta.getBody().getContent().getPassword());
        assertNotNull(respuesta.getHeaders().getLocation());
        verify(usuarioService).registrar(any(Usuario.class));
    }

    @Test
    @DisplayName("actualizarUsuario devuelve 200 OK cuando el usuario existe")
    void actualizarUsuario_existente_devuelveOk() {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioService.save(any(Usuario.class))).thenReturn(usuario);

        ResponseEntity<EntityModel<UsuarioDTO>> respuesta =
                usuarioController.actualizarUsuario(1L, usuarioDTO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("admin", respuesta.getBody().getContent().getUsername());
        verify(usuarioService).save(any(Usuario.class));
    }

    @Test
    @DisplayName("actualizarUsuario devuelve 404 cuando el usuario no existe")
    void actualizarUsuario_inexistente_devuelve404() {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<EntityModel<UsuarioDTO>> respuesta =
                usuarioController.actualizarUsuario(99L, usuarioDTO);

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
