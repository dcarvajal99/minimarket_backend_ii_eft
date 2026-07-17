package com.minimarket.mapper;

import com.minimarket.dto.DetalleVentaDTO;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import org.springframework.stereotype.Component;

/**
 * Conversor entre la entidad JPA {@link DetalleVenta} y su contrato de API
 * {@link DetalleVentaDTO}. Centraliza el mapeo para mantener separado el modelo
 * interno de persistencia del modelo expuesto por la API.
 */
@Component
public class DetalleVentaMapper {

    /** Entidad -> DTO (para las respuestas de la API). */
    public DetalleVentaDTO toDTO(DetalleVenta detalleVenta) {
        if (detalleVenta == null) {
            return null;
        }
        DetalleVentaDTO dto = new DetalleVentaDTO();
        dto.setId(detalleVenta.getId());
        dto.setCantidad(detalleVenta.getCantidad());
        dto.setPrecio(detalleVenta.getPrecio());
        if (detalleVenta.getVenta() != null) {
            dto.setVentaId(detalleVenta.getVenta().getId());
        }
        if (detalleVenta.getProducto() != null) {
            dto.setProductoId(detalleVenta.getProducto().getId());
        }
        return dto;
    }

    /**
     * DTO -> entidad (para las peticiones de creacion/actualizacion).
     * La venta y el producto se referencian por id; el servicio/JPA resuelve
     * las relaciones.
     */
    public DetalleVenta toEntity(DetalleVentaDTO dto) {
        if (dto == null) {
            return null;
        }
        DetalleVenta detalleVenta = new DetalleVenta();
        detalleVenta.setId(dto.getId());
        detalleVenta.setCantidad(dto.getCantidad());
        detalleVenta.setPrecio(dto.getPrecio());
        if (dto.getVentaId() != null) {
            Venta venta = new Venta();
            venta.setId(dto.getVentaId());
            detalleVenta.setVenta(venta);
        }
        if (dto.getProductoId() != null) {
            Producto producto = new Producto();
            producto.setId(dto.getProductoId());
            detalleVenta.setProducto(producto);
        }
        return detalleVenta;
    }
}
