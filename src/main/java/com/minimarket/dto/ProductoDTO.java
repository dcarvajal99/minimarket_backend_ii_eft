package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Contrato de API (DTO) del recurso Producto.
 *
 * <p>Separa el modelo expuesto por la API de la entidad JPA {@code Producto},
 * dando control sobre la serializacion, la validacion de entrada y la evolucion
 * del contrato sin filtrar detalles internos de persistencia (mejora sugerida
 * en la retroalimentacion de la Semana 8). Las reglas de Bean Validation
 * rechazan datos invalidos desde el origen.</p>
 */
@Schema(description = "Contrato de API de un producto del catalogo de MiniMarket Plus.")
public class ProductoDTO {

    @Schema(description = "Identificador unico del producto.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Schema(description = "Nombre del producto.", example = "Leche 1L",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que cero")
    @Schema(description = "Precio del producto en pesos.", example = "1200.0",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Double precio;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    @Schema(description = "Unidades disponibles en stock.", example = "30",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stock;

    @NotNull(message = "La categoria (id) es obligatoria")
    @Schema(description = "Identificador de la categoria a la que pertenece el producto.",
            example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long categoriaId;

    @Schema(description = "Nombre de la categoria (solo lectura, informativo).",
            example = "Bebidas", accessMode = Schema.AccessMode.READ_ONLY)
    private String categoriaNombre;

    public ProductoDTO() {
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

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }
}
