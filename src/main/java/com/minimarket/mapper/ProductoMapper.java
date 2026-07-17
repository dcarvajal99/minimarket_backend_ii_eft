package com.minimarket.mapper;

import com.minimarket.dto.ProductoDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import org.springframework.stereotype.Component;

/**
 * Conversor entre la entidad JPA {@link Producto} y su contrato de API
 * {@link ProductoDTO}. Centraliza el mapeo para mantener separado el modelo
 * interno de persistencia del modelo expuesto por la API.
 */
@Component
public class ProductoMapper {

    /** Entidad -> DTO (para las respuestas de la API). */
    public ProductoDTO toDTO(Producto producto) {
        if (producto == null) {
            return null;
        }
        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setNombre(producto.getNombre());
        dto.setPrecio(producto.getPrecio());
        dto.setStock(producto.getStock());
        if (producto.getCategoria() != null) {
            dto.setCategoriaId(producto.getCategoria().getId());
            dto.setCategoriaNombre(producto.getCategoria().getNombre());
        }
        return dto;
    }

    /**
     * DTO -> entidad (para las peticiones de creacion/actualizacion).
     * La categoria se referencia por id; el servicio/JPA resuelve la relacion.
     */
    public Producto toEntity(ProductoDTO dto) {
        if (dto == null) {
            return null;
        }
        Producto producto = new Producto();
        producto.setId(dto.getId());
        producto.setNombre(dto.getNombre());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());
        if (dto.getCategoriaId() != null) {
            Categoria categoria = new Categoria();
            categoria.setId(dto.getCategoriaId());
            producto.setCategoria(categoria);
        }
        return producto;
    }
}
