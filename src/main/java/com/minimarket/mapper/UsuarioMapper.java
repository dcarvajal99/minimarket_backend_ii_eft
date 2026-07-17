package com.minimarket.mapper;

import com.minimarket.dto.UsuarioDTO;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Conversor entre la entidad JPA {@link Usuario} y su contrato de API
 * {@link UsuarioDTO}. La contrasena nunca se copia hacia el DTO de salida
 * (el DTO la marca WRITE_ONLY); al mapear DTO -> entidad si se traslada para
 * que el servicio la cifre con BCrypt.
 */
@Component
public class UsuarioMapper {

    public UsuarioDTO toDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setUsername(usuario.getUsername());
        // La contrasena NO se copia hacia el DTO de salida.
        if (usuario.getRoles() != null) {
            dto.setRoles(usuario.getRoles().stream()
                    .map(Rol::getNombre)
                    .collect(Collectors.toSet()));
        }
        return dto;
    }

    public Usuario toEntity(UsuarioDTO dto) {
        if (dto == null) {
            return null;
        }
        Usuario usuario = new Usuario();
        usuario.setId(dto.getId());
        usuario.setUsername(dto.getUsername());
        usuario.setPassword(dto.getPassword());
        return usuario;
    }
}
