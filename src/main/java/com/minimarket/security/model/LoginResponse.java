package com.minimarket.security.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * DTO de respuesta del login: devuelve el token JWT junto con el username y
 * los roles del usuario autenticado, evitando exponer la entidad Usuario.
 */
@Schema(description = "Respuesta del login: token JWT, usuario y roles.")
public class LoginResponse {

    @Schema(description = "Token JWT firmado. Enviar como 'Authorization: Bearer <token>'.",
            example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "Esquema del token.", example = "Bearer")
    private String tipo = "Bearer";

    @Schema(description = "Nombre del usuario autenticado.", example = "admin")
    private String username;

    @Schema(description = "Roles asignados al usuario.", example = "[\"ROLE_ADMIN\"]")
    private List<String> roles;

    public LoginResponse(String token, String username, List<String> roles) {
        this.token = token;
        this.username = username;
        this.roles = roles;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
