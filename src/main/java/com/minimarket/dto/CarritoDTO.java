package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Contrato de API (DTO) del recurso Carrito. Expone el usuario y el producto
 * por su id, sin las entidades JPA completas.
 */
@Schema(description = "Contrato de API de un item del carrito de compras.")
public class CarritoDTO {

    @Schema(description = "Identificador del item del carrito.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El usuario (id) es obligatorio")
    @Schema(description = "Identificador del usuario dueno del carrito.", example = "4",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Long usuarioId;

    @NotNull(message = "El producto (id) es obligatorio")
    @Schema(description = "Identificador del producto agregado al carrito.", example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productoId;

    @Schema(description = "Nombre del producto (solo lectura).", example = "Agua Mineral 1L",
            accessMode = Schema.AccessMode.READ_ONLY)
    private String productoNombre;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que cero")
    @Schema(description = "Cantidad de unidades del producto en el carrito.", example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;

    public CarritoDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
