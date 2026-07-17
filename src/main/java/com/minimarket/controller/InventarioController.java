package com.minimarket.controller;

import com.minimarket.dto.InventarioDTO;
import com.minimarket.entity.Inventario;
import com.minimarket.hateoas.InventarioModelAssembler;
import com.minimarket.mapper.InventarioMapper;
import com.minimarket.service.InventarioService;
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
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Registro y consulta de movimientos de inventario (entradas y salidas de stock).")
@SecurityRequirement(name = "autenticacionBearer")
public class InventarioController {

    private final InventarioService inventarioService;
    private final InventarioMapper inventarioMapper;
    private final InventarioModelAssembler assembler;

    public InventarioController(InventarioService inventarioService,
                                InventarioMapper inventarioMapper,
                                InventarioModelAssembler assembler) {
        this.inventarioService = inventarioService;
        this.inventarioMapper = inventarioMapper;
        this.assembler = assembler;
    }

    @Operation(summary = "Listar movimientos de inventario",
            description = "Obtiene la lista completa de movimientos de inventario en formato HAL, "
                    + "cada uno con sus enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de movimientos obtenida correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = InventarioDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public CollectionModel<EntityModel<InventarioDTO>> listarMovimientosDeInventario() {
        List<EntityModel<InventarioDTO>> movimientos = inventarioService.findAll().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(movimientos,
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withSelfRel());
    }

    @Operation(summary = "Obtener movimiento por ID",
            description = "Devuelve un movimiento de inventario segun su identificador, en formato HAL, "
                    + "con enlaces HATEOAS a si mismo, a la coleccion y al producto asociado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento encontrado",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = InventarioDTO.class))),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<InventarioDTO>> obtenerMovimientoPorId(
            @Parameter(description = "Identificador del movimiento de inventario", example = "1", required = true)
            @PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        return (inventario != null)
                ? ResponseEntity.ok(assembler.toModel(inventario))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar movimiento de inventario",
            description = "Registra un nuevo movimiento de inventario (entrada o salida) para un producto "
                    + "existente. Los datos se validan desde el origen. Devuelve 201 Created con Location.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimiento registrado correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = InventarioDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<InventarioDTO>> registrarMovimiento(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del movimiento de inventario a registrar",
                    content = @Content(examples = @ExampleObject(name = "Movimiento nuevo",
                            value = """
                                    {
                                      "productoId": 1,
                                      "cantidad": 20,
                                      "tipoMovimiento": "Entrada",
                                      "fechaMovimiento": "2026-07-06T15:30:00.000+00:00"
                                    }""")))
            @Valid @RequestBody InventarioDTO inventarioDTO) {
        Inventario guardado = inventarioService.save(inventarioMapper.toEntity(inventarioDTO));
        EntityModel<InventarioDTO> modelo = assembler.toModel(guardado);
        URI location = modelo.getRequiredLink("self").toUri();
        return ResponseEntity.created(location).body(modelo);
    }

    @Operation(summary = "Actualizar movimiento de inventario",
            description = "Actualiza un movimiento de inventario existente identificado por su ID. "
                    + "Los datos se validan desde el origen.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento actualizado correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = InventarioDTO.class))),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<InventarioDTO>> actualizarMovimiento(
            @Parameter(description = "Identificador del movimiento a actualizar", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody InventarioDTO inventarioDTO) {
        Inventario existente = inventarioService.findById(id);
        if (existente != null) {
            Inventario inventario = inventarioMapper.toEntity(inventarioDTO);
            inventario.setId(id);
            return ResponseEntity.ok(assembler.toModel(inventarioService.save(inventario)));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar movimiento de inventario",
            description = "Elimina un movimiento de inventario por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Movimiento eliminado (sin contenido)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMovimiento(
            @Parameter(description = "Identificador del movimiento a eliminar", example = "1", required = true)
            @PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            inventarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
