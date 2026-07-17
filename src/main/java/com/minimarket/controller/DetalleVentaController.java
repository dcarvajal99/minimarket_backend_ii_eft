package com.minimarket.controller;

import com.minimarket.dto.DetalleVentaDTO;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.mapper.DetalleVentaMapper;
import com.minimarket.service.DetalleVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/detalle-ventas")
@Tag(name = "Detalle de ventas", description = "Consulta y registro de las lineas de detalle de cada venta.")
@SecurityRequirement(name = "autenticacionBearer")
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;
    private final DetalleVentaMapper detalleVentaMapper;

    public DetalleVentaController(DetalleVentaService detalleVentaService,
                                  DetalleVentaMapper detalleVentaMapper) {
        this.detalleVentaService = detalleVentaService;
        this.detalleVentaMapper = detalleVentaMapper;
    }

    @Operation(summary = "Listar detalles de venta",
            description = "Obtiene todas las lineas de detalle registradas en las ventas de MiniMarket Plus.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de detalles de venta obtenida correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DetalleVentaDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public List<DetalleVentaDTO> listarDetalleVentas() {
        return detalleVentaService.findAll().stream()
                .map(detalleVentaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Obtener detalle de venta por ID",
            description = "Devuelve la informacion de una linea de detalle de venta segun su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de venta encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DetalleVentaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<DetalleVentaDTO> obtenerDetalleVentaPorId(
            @Parameter(description = "Identificador del detalle de venta", example = "1", required = true)
            @PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        return (detalleVenta != null)
                ? ResponseEntity.ok(detalleVentaMapper.toDTO(detalleVenta))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar detalle de venta",
            description = "Registra una nueva linea de detalle asociada a una venta y un producto existentes. "
                    + "Los datos se validan desde el origen (Bean Validation). Devuelve 201 Created con la "
                    + "cabecera Location apuntando al recurso creado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Detalle de venta registrado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DetalleVentaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<DetalleVentaDTO> guardarDetalleVenta(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del detalle de venta a registrar",
                    content = @Content(examples = @ExampleObject(name = "Detalle de venta nuevo",
                            value = """
                                    {
                                      "ventaId": 1,
                                      "productoId": 1,
                                      "cantidad": 2,
                                      "precio": 890.0
                                    }""")))
            @Valid @RequestBody DetalleVentaDTO detalleVentaDTO) {
        DetalleVenta guardado = detalleVentaService.save(detalleVentaMapper.toEntity(detalleVentaDTO));
        DetalleVentaDTO dto = detalleVentaMapper.toDTO(guardado);
        // 201 Created + cabecera Location apuntando al recurso recien creado.
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.getId()).toUri();
        return ResponseEntity.created(location).body(dto);
    }

    @Operation(summary = "Actualizar detalle de venta",
            description = "Actualiza los datos de una linea de detalle de venta existente identificada por su ID. "
                    + "Los datos se validan desde el origen.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de venta actualizado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DetalleVentaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<DetalleVentaDTO> actualizarDetalleVenta(
            @Parameter(description = "Identificador del detalle de venta a actualizar", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody DetalleVentaDTO detalleVentaDTO) {
        DetalleVenta existente = detalleVentaService.findById(id);
        if (existente != null) {
            DetalleVenta detalleVenta = detalleVentaMapper.toEntity(detalleVentaDTO);
            detalleVenta.setId(id);
            return ResponseEntity.ok(detalleVentaMapper.toDTO(detalleVentaService.save(detalleVenta)));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar detalle de venta",
            description = "Elimina una linea de detalle de venta por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Detalle de venta eliminado (sin contenido)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetalleVenta(
            @Parameter(description = "Identificador del detalle de venta a eliminar", example = "1", required = true)
            @PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        if (detalleVenta != null) {
            detalleVentaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
