package com.minimarket.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del manejador global de excepciones. Cada handler se prueba
 * instanciando GlobalExceptionHandler directamente y llamando al metodo con una
 * excepcion de ejemplo y un HttpServletRequest simulado, verificando el codigo
 * HTTP y el cuerpo ErrorResponse devuelto. Se cubren tambien los distintos
 * constructores de las excepciones de dominio.
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest();
        request.setRequestURI("/api/test");
    }

    @Test
    @DisplayName("handleStock devuelve 409 Conflict con el mensaje de la excepcion")
    void handleStock_devuelve409() {
        StockInsuficienteException ex = new StockInsuficienteException("No hay stock");

        ResponseEntity<ErrorResponse> respuesta = handler.handleStock(ex, request);

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
        ErrorResponse body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(409, body.getStatus());
        assertEquals("Conflict", body.getError());
        assertEquals("No hay stock", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    @DisplayName("handleNotFound devuelve 404 Not Found con el mensaje de la excepcion")
    void handleNotFound_devuelve404() {
        RecursoNoEncontradoException ex = new RecursoNoEncontradoException("Producto no existe");

        ResponseEntity<ErrorResponse> respuesta = handler.handleNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        ErrorResponse body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(404, body.getStatus());
        assertEquals("Not Found", body.getError());
        assertEquals("Producto no existe", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    @DisplayName("handleValidation devuelve 400 Bad Request con los errores por campo")
    void handleValidation_devuelve400ConErroresPorCampo() {
        FieldError fieldError = new FieldError("producto", "nombre", "El nombre es obligatorio");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ErrorResponse> respuesta = handler.handleValidation(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        ErrorResponse body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());
        assertEquals("La validacion de la entrada fallo", body.getMessage());
        assertNotNull(body.getValidationErrors());
        assertEquals("El nombre es obligatorio", body.getValidationErrors().get("nombre"));
    }

    @Test
    @DisplayName("handleDatosInvalidos devuelve 400 Bad Request con el mensaje de la excepcion")
    void handleDatosInvalidos_devuelve400() {
        DatosInvalidosException ex = new DatosInvalidosException("Cantidad no positiva");

        ResponseEntity<ErrorResponse> respuesta = handler.handleDatosInvalidos(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        ErrorResponse body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());
        assertEquals("Cantidad no positiva", body.getMessage());
    }

    @Test
    @DisplayName("handleIllegalArgument devuelve 400 Bad Request con el mensaje de la excepcion")
    void handleIllegalArgument_devuelve400() {
        IllegalArgumentException ex = new IllegalArgumentException("Argumento invalido");

        ResponseEntity<ErrorResponse> respuesta = handler.handleIllegalArgument(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        ErrorResponse body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());
        assertEquals("Argumento invalido", body.getMessage());
    }

    @Test
    @DisplayName("handleBadCredentials devuelve 401 Unauthorized con mensaje generico")
    void handleBadCredentials_devuelve401() {
        BadCredentialsException ex = new BadCredentialsException("credenciales malas");

        ResponseEntity<ErrorResponse> respuesta = handler.handleBadCredentials(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED, respuesta.getStatusCode());
        ErrorResponse body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(401, body.getStatus());
        assertEquals("Unauthorized", body.getError());
        assertEquals("Credenciales invalidas", body.getMessage());
    }

    @Test
    @DisplayName("handleAccessDenied devuelve 403 Forbidden con mensaje generico")
    void handleAccessDenied_devuelve403() {
        AccessDeniedException ex = new AccessDeniedException("acceso denegado");

        ResponseEntity<ErrorResponse> respuesta = handler.handleAccessDenied(ex, request);

        assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
        ErrorResponse body = respuesta.getBody();
        assertNotNull(body);
        assertEquals(403, body.getStatus());
        assertEquals("Forbidden", body.getError());
        assertEquals("No tiene permisos para acceder a este recurso", body.getMessage());
    }

    @Test
    @DisplayName("StockInsuficienteException con constructor de detalle arma el mensaje esperado")
    void stockInsuficienteException_constructorDetalle() {
        StockInsuficienteException ex = new StockInsuficienteException(10L, 50, 30);

        assertEquals(
                "Stock insuficiente para el producto 10: solicitado=50, disponible=30",
                ex.getMessage());
    }

    @Test
    @DisplayName("StockInsuficienteException con constructor de mensaje conserva el texto")
    void stockInsuficienteException_constructorMensaje() {
        StockInsuficienteException ex = new StockInsuficienteException("Sin stock");

        assertEquals("Sin stock", ex.getMessage());
    }

    @Test
    @DisplayName("RecursoNoEncontradoException con constructor recurso e id arma el mensaje esperado")
    void recursoNoEncontradoException_constructorRecursoId() {
        RecursoNoEncontradoException ex = new RecursoNoEncontradoException("Producto", 7L);

        assertEquals("Producto no encontrado con id 7", ex.getMessage());
    }

    @Test
    @DisplayName("RecursoNoEncontradoException con constructor de mensaje conserva el texto")
    void recursoNoEncontradoException_constructorMensaje() {
        RecursoNoEncontradoException ex = new RecursoNoEncontradoException("No existe");

        assertEquals("No existe", ex.getMessage());
    }
}
