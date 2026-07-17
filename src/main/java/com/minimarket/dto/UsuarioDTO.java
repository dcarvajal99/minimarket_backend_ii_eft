package com.minimarket.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Contrato de API (DTO) del recurso Usuario.
 *
 * <p>La contrasena se acepta solo en escritura ({@code WRITE_ONLY}) y nunca se
 * expone en las respuestas, protegiendo las credenciales. Los roles se exponen
 * por su nombre, sin la entidad JPA Rol completa.</p>
 */
@Schema(description = "Contrato de API de un usuario del sistema.")
public class UsuarioDTO {

    @Schema(description = "Identificador del usuario.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 50, message = "El nombre de usuario no puede superar los 50 caracteres")
    @Schema(description = "Nombre de usuario unico.", example = "cajero1",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank(message = "La contrasena es obligatoria")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "Contrasena (se almacena cifrada con BCrypt; solo escritura).",
            example = "clave123", accessMode = Schema.AccessMode.WRITE_ONLY,
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "Nombres de los roles del usuario (solo lectura).",
            example = "[\"ROLE_CAJERO\"]", accessMode = Schema.AccessMode.READ_ONLY)
    private Set<String> roles;

    public UsuarioDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}
