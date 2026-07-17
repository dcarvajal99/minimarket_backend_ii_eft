package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Contrato de API (DTO) del recurso DetalleVenta.
 *
 * <p>Separa el modelo expuesto por la API de la entidad JPA {@code DetalleVenta},
 * dando control sobre la serializacion, la validacion de entrada y la evolucion
 * del contrato sin filtrar detalles internos de persistencia (mejora sugerida
 * en la retroalimentacion de la Semana 8). Expone la venta y el producto por sus
 * identificadores ({@code ventaId}, {@code productoId}) en vez de las entidades
 * completas, evitando recursion y fugas del modelo interno.</p>
 */
@Schema(description = "Contrato de API de una linea de detalle de una venta.")
public class DetalleVentaDTO {

    @Schema(description = "Identificador unico del detalle de venta.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "La venta (id) es obligatoria")
    @Schema(description = "Identificador de la venta a la que pertenece el detalle.",
            example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long ventaId;

    @NotNull(message = "El producto (id) es obligatorio")
    @Schema(description = "Identificador del producto vendido en esta linea.",
            example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que cero")
    @Schema(description = "Cantidad de unidades vendidas del producto.", example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que cero")
    @Schema(description = "Precio unitario aplicado al momento de la venta.", example = "890.0",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Double precio;

    public DetalleVentaDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVentaId() {
        return ventaId;
    }

    public void setVentaId(Long ventaId) {
        this.ventaId = ventaId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }
}
