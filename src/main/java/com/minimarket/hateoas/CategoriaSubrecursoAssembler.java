package com.minimarket.hateoas;

import com.minimarket.controller.ProductoController;
import com.minimarket.dto.CategoriaDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.mapper.CategoriaMapper;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Ensamblador HATEOAS del subrecurso "categoria de un producto"
 * (GET /api/productos/{id}/categoria). Centraliza la construccion de los
 * enlaces self, producto y productos para el subrecurso navegable.
 */
@Component
public class CategoriaSubrecursoAssembler {

    private final CategoriaMapper categoriaMapper;

    public CategoriaSubrecursoAssembler(CategoriaMapper categoriaMapper) {
        this.categoriaMapper = categoriaMapper;
    }

    /**
     * Construye el modelo HATEOAS de la categoria de un producto, con enlaces
     * al propio subrecurso (self), al producto y a la coleccion de productos.
     */
    public EntityModel<CategoriaDTO> toModel(Long productoId, Categoria categoria) {
        CategoriaDTO dto = categoriaMapper.toDTO(categoria);
        return EntityModel.of(dto,
                linkTo(methodOn(ProductoController.class).obtenerCategoriaDelProducto(productoId)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(productoId)).withRel("producto"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
    }
}
