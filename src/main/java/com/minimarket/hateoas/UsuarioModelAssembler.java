package com.minimarket.hateoas;

import com.minimarket.controller.UsuarioController;
import com.minimarket.dto.UsuarioDTO;
import com.minimarket.entity.Usuario;
import com.minimarket.mapper.UsuarioMapper;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Ensamblador HATEOAS centralizado del recurso Usuario: convierte la entidad a
 * su DTO (sin exponer la contrasena) y agrega los enlaces self y usuarios
 * (coleccion).
 */
@Component
public class UsuarioModelAssembler
        implements RepresentationModelAssembler<Usuario, EntityModel<UsuarioDTO>> {

    private final UsuarioMapper usuarioMapper;

    public UsuarioModelAssembler(UsuarioMapper usuarioMapper) {
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    @NonNull
    public EntityModel<UsuarioDTO> toModel(@NonNull Usuario usuario) {
        UsuarioDTO dto = usuarioMapper.toDTO(usuario);
        return EntityModel.of(dto,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("usuarios"));
    }
}
