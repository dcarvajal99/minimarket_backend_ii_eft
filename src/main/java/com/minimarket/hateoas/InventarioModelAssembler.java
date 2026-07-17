package com.minimarket.hateoas;

import com.minimarket.controller.InventarioController;
import com.minimarket.controller.ProductoController;
import com.minimarket.dto.InventarioDTO;
import com.minimarket.entity.Inventario;
import com.minimarket.mapper.InventarioMapper;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Ensamblador HATEOAS centralizado del recurso Inventario: convierte la entidad
 * a su DTO y agrega los enlaces self, inventario (coleccion) y producto
 * (enlace cruzado al ProductoController). Elimina la duplicacion del antiguo
 * metodo {@code toModel} del controlador.
 */
@Component
public class InventarioModelAssembler
        implements RepresentationModelAssembler<Inventario, EntityModel<InventarioDTO>> {

    private final InventarioMapper inventarioMapper;

    public InventarioModelAssembler(InventarioMapper inventarioMapper) {
        this.inventarioMapper = inventarioMapper;
    }

    @Override
    @NonNull
    public EntityModel<InventarioDTO> toModel(@NonNull Inventario inventario) {
        InventarioDTO dto = inventarioMapper.toDTO(inventario);
        EntityModel<InventarioDTO> modelo = EntityModel.of(dto,
                linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(inventario.getId())).withSelfRel(),
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("inventario"));
        // Enlace cruzado al producto solo si la relacion existe.
        if (inventario.getProducto() != null) {
            modelo.add(linkTo(methodOn(ProductoController.class)
                    .obtenerProductoPorId(inventario.getProducto().getId())).withRel("producto"));
        }
        return modelo;
    }
}
