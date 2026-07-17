package com.minimarket.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integracion que verifican que los endpoints incluyen los enlaces
 * HATEOAS (_links) en sus respuestas, que la respuesta se sirve en formato HAL
 * (application/hal+json) sobre DTOs, y que la seguridad protege los recursos.
 * Se apoya en los datos semilla cargados por DataLoader (producto y categoria
 * con id 1).
 */
@SpringBootTest
@AutoConfigureMockMvc
class HateoasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/productos/1 responde HAL con enlaces self, productos y categoria")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void obtenerProducto_incluyeEnlacesHateoas() throws Exception {
        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/hal+json"))
                .andExpect(jsonPath("$.categoriaId").exists())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.productos.href").exists())
                .andExpect(jsonPath("$._links.categoria.href").exists());
    }

    @Test
    @DisplayName("GET /api/productos devuelve una coleccion HAL con _embedded y _links")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void listarProductos_devuelveColeccionHal() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/hal+json"))
                .andExpect(jsonPath("$._embedded.productoDTOList").exists())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @DisplayName("GET /api/productos/1/categoria (subrecurso) incluye enlaces self, producto y productos")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void obtenerCategoriaDelProducto_incluyeEnlacesHateoas() throws Exception {
        mockMvc.perform(get("/api/productos/1/categoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.producto.href").exists())
                .andExpect(jsonPath("$._links.productos.href").exists());
    }

    @Test
    @DisplayName("Un recurso protegido sin autenticacion responde 401")
    void recursoProtegido_sinAutenticacion_devuelve401() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }
}
