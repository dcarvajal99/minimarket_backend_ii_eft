package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Date;

/**
 * Contrato de API (DTO) del recurso Inventario (movimiento de stock).
 * Expone el producto por su id, sin la entidad JPA completa.
 */
@Schema(description = "Contrato de API de un movimiento de inventario (entrada/salida de stock).")
public class InventarioDTO {

    @Schema(description = "Identificador del movimiento.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El producto (id) es obligatorio")
    @Schema(description = "Identificador del producto afectado por el movimiento.",
            example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productoId;

    @Schema(description = "Nombre del producto (solo lectura).", example = "Agua Mineral 1L",
            accessMode = Schema.AccessMode.READ_ONLY)
    private String productoNombre;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que cero")
    @Schema(description = "Cantidad de unidades del movimiento.", example = "10",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;

    @NotBlank(message = "El tipo de movimiento es obligatorio (Entrada/Salida)")
    @Schema(description = "Tipo de movimiento: Entrada o Salida.", example = "Entrada",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String tipoMovimiento;

    @Schema(description = "Fecha del movimiento.", example = "2026-07-16T12:00:00.000+00:00")
    private Date fechaMovimiento;

    public InventarioDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public Date getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void setFechaMovimiento(Date fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }
}
