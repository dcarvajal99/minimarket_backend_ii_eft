package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Contrato de API (DTO) del recurso Categoria. Expone solo id y nombre,
 * sin la coleccion de productos de la entidad JPA, evitando recursion y
 * fugas del modelo interno.
 */
@Schema(description = "Contrato de API de una categoria de productos.")
public class CategoriaDTO {

    @Schema(description = "Identificador unico de la categoria.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre de la categoria es obligatorio")
    @Size(max = 60, message = "El nombre no puede superar los 60 caracteres")
    @Schema(description = "Nombre de la categoria.", example = "Bebidas",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    public CategoriaDTO() {
    }

    public CategoriaDTO(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
