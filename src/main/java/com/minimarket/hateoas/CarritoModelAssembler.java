package com.minimarket.hateoas;

import com.minimarket.controller.CarritoController;
import com.minimarket.controller.ProductoController;
import com.minimarket.dto.CarritoDTO;
import com.minimarket.entity.Carrito;
import com.minimarket.mapper.CarritoMapper;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Ensamblador HATEOAS centralizado del recurso Carrito: agrega los enlaces
 * self, carrito (coleccion) y producto (enlace cruzado).
 */
@Component
public class CarritoModelAssembler
        implements RepresentationModelAssembler<Carrito, EntityModel<CarritoDTO>> {

    private final CarritoMapper carritoMapper;

    public CarritoModelAssembler(CarritoMapper carritoMapper) {
        this.carritoMapper = carritoMapper;
    }

    @Override
    @NonNull
    public EntityModel<CarritoDTO> toModel(@NonNull Carrito carrito) {
        CarritoDTO dto = carritoMapper.toDTO(carrito);
        EntityModel<CarritoDTO> modelo = EntityModel.of(dto,
                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(carrito.getId())).withSelfRel(),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("carrito"));
        if (carrito.getProducto() != null) {
            modelo.add(linkTo(methodOn(ProductoController.class)
                    .obtenerProductoPorId(carrito.getProducto().getId())).withRel("producto"));
        }
        return modelo;
    }
}
