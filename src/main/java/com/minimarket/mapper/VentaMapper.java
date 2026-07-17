package com.minimarket.mapper;

import com.minimarket.dto.VentaDTO;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import org.springframework.stereotype.Component;

/**
 * Conversor entre la entidad JPA {@link Venta} y su contrato de API
 * {@link VentaDTO}. Centraliza el mapeo para mantener separado el modelo
 * interno de persistencia del modelo expuesto por la API.
 */
@Component
public class VentaMapper {

    /** Entidad -> DTO (para las respuestas de la API). */
    public VentaDTO toDTO(Venta venta) {
        if (venta == null) {
            return null;
        }
        VentaDTO dto = new VentaDTO();
        dto.setId(venta.getId());
        dto.setFecha(venta.getFecha());
        if (venta.getUsuario() != null) {
            dto.setUsuarioId(venta.getUsuario().getId());
        }
        return dto;
    }

    /**
     * DTO -> entidad (para las peticiones de creacion/actualizacion).
     * El usuario se referencia por id; el servicio/JPA resuelve la relacion.
     */
    public Venta toEntity(VentaDTO dto) {
        if (dto == null) {
            return null;
        }
        Venta venta = new Venta();
        venta.setId(dto.getId());
        venta.setFecha(dto.getFecha());
        if (dto.getUsuarioId() != null) {
            Usuario usuario = new Usuario();
            usuario.setId(dto.getUsuarioId());
            venta.setUsuario(usuario);
        }
        return venta;
    }
}
