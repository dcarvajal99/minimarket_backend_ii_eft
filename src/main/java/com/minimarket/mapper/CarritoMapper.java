package com.minimarket.mapper;

import com.minimarket.dto.CarritoDTO;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import org.springframework.stereotype.Component;

/**
 * Conversor entre la entidad JPA {@link Carrito} y su contrato de API
 * {@link CarritoDTO}.
 */
@Component
public class CarritoMapper {

    public CarritoDTO toDTO(Carrito carrito) {
        if (carrito == null) {
            return null;
        }
        CarritoDTO dto = new CarritoDTO();
        dto.setId(carrito.getId());
        dto.setCantidad(carrito.getCantidad());
        if (carrito.getUsuario() != null) {
            dto.setUsuarioId(carrito.getUsuario().getId());
        }
        if (carrito.getProducto() != null) {
            dto.setProductoId(carrito.getProducto().getId());
            dto.setProductoNombre(carrito.getProducto().getNombre());
        }
        return dto;
    }

    public Carrito toEntity(CarritoDTO dto) {
        if (dto == null) {
            return null;
        }
        Carrito carrito = new Carrito();
        carrito.setId(dto.getId());
        carrito.setCantidad(dto.getCantidad());
        if (dto.getUsuarioId() != null) {
            Usuario usuario = new Usuario();
            usuario.setId(dto.getUsuarioId());
            carrito.setUsuario(usuario);
        }
        if (dto.getProductoId() != null) {
            Producto producto = new Producto();
            producto.setId(dto.getProductoId());
            carrito.setProducto(producto);
        }
        return carrito;
    }
}
