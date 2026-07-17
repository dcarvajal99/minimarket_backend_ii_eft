package com.minimarket.mapper;

import com.minimarket.dto.CategoriaDTO;
import com.minimarket.entity.Categoria;
import org.springframework.stereotype.Component;

/**
 * Conversor entre la entidad JPA {@link Categoria} y su contrato de API
 * {@link CategoriaDTO}.
 */
@Component
public class CategoriaMapper {

    public CategoriaDTO toDTO(Categoria categoria) {
        if (categoria == null) {
            return null;
        }
        return new CategoriaDTO(categoria.getId(), categoria.getNombre());
    }

    public Categoria toEntity(CategoriaDTO dto) {
        if (dto == null) {
            return null;
        }
        Categoria categoria = new Categoria();
        categoria.setId(dto.getId());
        categoria.setNombre(dto.getNombre());
        return categoria;
    }
}
