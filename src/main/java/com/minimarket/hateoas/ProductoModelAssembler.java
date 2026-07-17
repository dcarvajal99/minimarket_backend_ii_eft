package com.minimarket.hateoas;

import com.minimarket.controller.ProductoController;
import com.minimarket.dto.ProductoDTO;
import com.minimarket.entity.Producto;
import com.minimarket.mapper.ProductoMapper;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Ensamblador HATEOAS centralizado para el recurso Producto.
 *
 * <p>Implementa {@link RepresentationModelAssembler} de Spring HATEOAS para
 * concentrar en un unico lugar la conversion de la entidad a su DTO y la
 * construccion de los enlaces hipermedia (self, coleccion y subrecurso
 * categoria). Asi se elimina la duplicacion del metodo {@code toModel} que
 * antes vivia en el controlador (mejora sugerida en la retroalimentacion de la
 * Semana 8: "construccion de enlaces HATEOAS centralizada").</p>
 */
@Component
public class ProductoModelAssembler
        implements RepresentationModelAssembler<Producto, EntityModel<ProductoDTO>> {

    private final ProductoMapper productoMapper;

    public ProductoModelAssembler(ProductoMapper productoMapper) {
        this.productoMapper = productoMapper;
    }

    @Override
    @NonNull
    public EntityModel<ProductoDTO> toModel(@NonNull Producto producto) {
        ProductoDTO dto = productoMapper.toDTO(producto);
        return EntityModel.of(dto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(ProductoController.class).obtenerCategoriaDelProducto(producto.getId())).withRel("categoria"));
    }
}
