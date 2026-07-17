package com.minimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

/**
 * Contrato de API (DTO) del recurso Venta.
 *
 * <p>Separa el modelo expuesto por la API de la entidad JPA {@code Venta},
 * dando control sobre la serializacion, la validacion de entrada y la evolucion
 * del contrato sin filtrar detalles internos de persistencia (mejora sugerida
 * en la retroalimentacion de la Semana 8). Expone el usuario por su id
 * ({@code usuarioId}) en vez de la entidad {@code Usuario} completa y omite la
 * lista de detalles, evitando fugas del modelo interno y recursion.</p>
 */
@Schema(description = "Contrato de API de una venta registrada en MiniMarket Plus.")
public class VentaDTO {

    @Schema(description = "Identificador unico de la venta.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El usuario (id) es obligatorio")
    @Schema(description = "Identificador del usuario (cajero) que registro la venta.",
            example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long usuarioId;

    @NotNull(message = "La fecha es obligatoria")
    @Schema(description = "Fecha y hora de la venta.", example = "2026-07-06T15:45:00.000+00:00",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Date fecha;

    public VentaDTO() {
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

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }
}
