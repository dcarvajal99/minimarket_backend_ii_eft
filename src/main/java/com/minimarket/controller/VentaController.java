package com.minimarket.controller;

import com.minimarket.dto.VentaDTO;
import com.minimarket.entity.Venta;
import com.minimarket.mapper.VentaMapper;
import com.minimarket.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro y consulta de las ventas realizadas en MiniMarket Plus.")
@SecurityRequirement(name = "autenticacionBearer")
public class VentaController {

    private final VentaService ventaService;
    private final VentaMapper ventaMapper;

    public VentaController(VentaService ventaService,
                           VentaMapper ventaMapper) {
        this.ventaService = ventaService;
        this.ventaMapper = ventaMapper;
    }

    @Operation(summary = "Listar ventas",
            description = "Obtiene la lista completa de las ventas registradas en MiniMarket Plus.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de ventas obtenida correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VentaDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public List<VentaDTO> listarVentas() {
        return ventaService.findAll().stream()
                .map(ventaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Obtener venta por ID",
            description = "Devuelve la informacion detallada de una venta registrada segun su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VentaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<VentaDTO> obtenerVentaPorId(
            @Parameter(description = "Identificador de la venta", example = "1", required = true)
            @PathVariable Long id) {
        Venta venta = ventaService.findById(id);
        return (venta != null)
                ? ResponseEntity.ok(ventaMapper.toDTO(venta))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar venta",
            description = "Registra una nueva venta en MiniMarket Plus. Requiere un usuario existente. "
                    + "Los datos se validan desde el origen (Bean Validation). Devuelve 201 Created con la "
                    + "cabecera Location apuntando al recurso creado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venta registrada correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VentaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<VentaDTO> guardarVenta(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos de la venta a registrar",
                    content = @Content(examples = @ExampleObject(name = "Venta nueva",
                            value = """
                                    {
                                      "usuarioId": 1,
                                      "fecha": "2026-07-06T15:45:00.000+00:00"
                                    }""")))
            @Valid @RequestBody VentaDTO ventaDTO) {
        Venta guardada = ventaService.save(ventaMapper.toEntity(ventaDTO));
        VentaDTO dto = ventaMapper.toDTO(guardada);
        // 201 Created + cabecera Location apuntando al recurso recien creado.
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.getId()).toUri();
        return ResponseEntity.created(location).body(dto);
    }
}
