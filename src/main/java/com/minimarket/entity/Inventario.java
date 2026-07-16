package com.minimarket.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Date;
import java.util.Objects;

@Entity
@Schema(description = "Movimiento de inventario (entrada o salida de stock) asociado a un producto.")
public class Inventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador unico del movimiento de inventario.", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El producto es obligatorio")
    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    @Schema(description = "Producto afectado por el movimiento.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Producto producto;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a cero")
    @Column(nullable = false)
    @Schema(description = "Cantidad de unidades del movimiento.", example = "20",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;

    @NotBlank(message = "El tipo de movimiento es obligatorio")
    @Column(nullable = false)
    @Schema(description = "Tipo de movimiento: Entrada (reabastecimiento) o Salida (consumo).",
            example = "Entrada", allowableValues = {"Entrada", "Salida"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String tipoMovimiento; // Ejemplo: "Entrada" o "Salida"

    @NotNull(message = "La fecha de movimiento es obligatoria")
    @Column(nullable = false)
    @Schema(description = "Fecha y hora en que se registro el movimiento.",
            example = "2026-07-06T15:30:00.000+00:00",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Date fechaMovimiento;

    public Inventario() {
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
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

    // equals y hashCode basados en la identidad de negocio (id),
    // para evitar comparaciones por referencia en pruebas y colecciones.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Inventario that = (Inventario) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Inventario{id=" + id + ", cantidad=" + cantidad + ", tipoMovimiento='" + tipoMovimiento + "'}";
    }
}
