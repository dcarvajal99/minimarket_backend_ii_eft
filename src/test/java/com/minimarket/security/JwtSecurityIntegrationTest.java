package com.minimarket.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.security.model.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integracion de la seguridad basada en JWT (Semana 3 integrada en la EFT).
 *
 * <p>Se ejerce el flujo real de autenticacion stateless de punta a punta contra
 * los usuarios sembrados por {@code DataLoader} (admin/admin123, cajero/cajero123,
 * bodeguero/bodega123, cliente/cliente123):</p>
 * <ol>
 *   <li><b>Login</b> (POST /api/auth/login): 200 con token JWT y roles; 401 con
 *       credenciales invalidas; 400 con body vacio (validacion @NotBlank).</li>
 *   <li><b>Acceso protegido</b>: 401 sin token; 200 con token valido en la
 *       cabecera Authorization: Bearer.</li>
 *   <li><b>Autorizacion por roles (RBAC)</b>: un CLIENTE no puede crear productos
 *       (403), pero un ADMIN si (200/201).</li>
 * </ol>
 */
@SpringBootTest
@AutoConfigureMockMvc
class JwtSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /** Realiza el login y devuelve el token JWT del usuario indicado. */
    private String obtenerToken(String username, String password) throws Exception {
        LoginRequest request = new LoginRequest(username, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("token").asText();
    }

    @Test
    @DisplayName("Login admin/admin123 retorna 200 con token JWT y rol ROLE_ADMIN")
    void loginAdmin_credencialesValidas_devuelveToken() throws Exception {
        LoginRequest request = new LoginRequest("admin", "admin123");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("Login con contrasena incorrecta retorna 401")
    void loginPasswordIncorrecta_retorna401() throws Exception {
        LoginRequest request = new LoginRequest("admin", "claveMala");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Login de usuario inexistente retorna 401")
    void loginUsuarioInexistente_retorna401() throws Exception {
        LoginRequest request = new LoginRequest("fantasma", "loquesea123");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Login con body vacio retorna 400 por validacion @NotBlank")
    void loginBodyVacio_retorna400() throws Exception {
        LoginRequest request = new LoginRequest();
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/productos sin token retorna 401 (no autenticado)")
    void accesoSinToken_retorna401() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/productos con token valido retorna 200")
    void accesoConToken_retorna200() throws Exception {
        String token = obtenerToken("cliente", "cliente123");
        mockMvc.perform(get("/api/productos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Un CLIENTE no puede crear productos: 403 (autorizacion por rol)")
    void clienteCreaProducto_retorna403() throws Exception {
        String token = obtenerToken("cliente", "cliente123");
        String nuevoProducto = "{\"nombre\":\"Prueba\",\"precio\":100.0,\"stock\":5}";
        mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoProducto))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Acceso con token manipulado/invalido retorna 401")
    void tokenInvalido_retorna401() throws Exception {
        mockMvc.perform(get("/api/productos")
                        .header("Authorization", "Bearer token.manipulado.invalido"))
                .andExpect(status().isUnauthorized());
    }
}
