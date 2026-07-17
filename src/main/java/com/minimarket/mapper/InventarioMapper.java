package com.minimarket.mapper;

import com.minimarket.dto.InventarioDTO;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import org.springframework.stereotype.Component;

/**
 * Conversor entre la entidad JPA {@link Inventario} y su contrato de API
 * {@link InventarioDTO}.
 */
@Component
public class InventarioMapper {

    public InventarioDTO toDTO(Inventario inventario) {
        if (inventario == null) {
            return null;
        }
        InventarioDTO dto = new InventarioDTO();
        dto.setId(inventario.getId());
        dto.setCantidad(inventario.getCantidad());
        dto.setTipoMovimiento(inventario.getTipoMovimiento());
        dto.setFechaMovimiento(inventario.getFechaMovimiento());
        if (inventario.getProducto() != null) {
            dto.setProductoId(inventario.getProducto().getId());
            dto.setProductoNombre(inventario.getProducto().getNombre());
        }
        return dto;
    }

    public Inventario toEntity(InventarioDTO dto) {
        if (dto == null) {
            return null;
        }
        Inventario inventario = new Inventario();
        inventario.setId(dto.getId());
        inventario.setCantidad(dto.getCantidad());
        inventario.setTipoMovimiento(dto.getTipoMovimiento());
        inventario.setFechaMovimiento(dto.getFechaMovimiento());
        if (dto.getProductoId() != null) {
            Producto producto = new Producto();
            producto.setId(dto.getProductoId());
            inventario.setProducto(producto);
        }
        return inventario;
    }
}
