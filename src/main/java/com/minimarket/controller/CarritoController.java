package com.minimarket.controller;

import com.minimarket.dto.CarritoDTO;
import com.minimarket.entity.Carrito;
import com.minimarket.hateoas.CarritoModelAssembler;
import com.minimarket.mapper.CarritoMapper;
import com.minimarket.service.CarritoService;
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
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Gestion del carrito de compras: productos y cantidades por usuario.")
@SecurityRequirement(name = "autenticacionBearer")
public class CarritoController {

    private final CarritoService carritoService;
    private final CarritoMapper carritoMapper;
    private final CarritoModelAssembler assembler;

    public CarritoController(CarritoService carritoService,
                             CarritoMapper carritoMapper,
                             CarritoModelAssembler assembler) {
        this.carritoService = carritoService;
        this.carritoMapper = carritoMapper;
        this.assembler = assembler;
    }

    @Operation(summary = "Listar carrito",
            description = "Obtiene la lista completa de items del carrito en formato HAL, cada uno "
                    + "con sus enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de items del carrito obtenida correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = CarritoDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public CollectionModel<EntityModel<CarritoDTO>> listarCarrito() {
        List<EntityModel<CarritoDTO>> items = carritoService.findAll().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(items,
                linkTo(methodOn(CarritoController.class).listarCarrito()).withSelfRel());
    }

    @Operation(summary = "Obtener item del carrito por ID",
            description = "Devuelve un item del carrito segun su identificador, en formato HAL, con "
                    + "enlaces HATEOAS a si mismo, a la coleccion y a su producto.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item del carrito encontrado",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = CarritoDTO.class))),
            @ApiResponse(responseCode = "404", description = "Item del carrito no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<CarritoDTO>> obtenerCarritoPorId(
            @Parameter(description = "Identificador del item del carrito", example = "1", required = true)
            @PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        return (carrito != null)
                ? ResponseEntity.ok(assembler.toModel(carrito))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Agregar producto al carrito",
            description = "Agrega un producto con su cantidad al carrito de un usuario. Los datos se "
                    + "validan desde el origen. Devuelve 201 Created con Location.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto agregado al carrito correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = CarritoDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<CarritoDTO>> agregarProductoAlCarrito(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del producto a agregar al carrito",
                    content = @Content(examples = @ExampleObject(name = "Item de carrito nuevo",
                            value = """
                                    {
                                      "usuarioId": 4,
                                      "productoId": 1,
                                      "cantidad": 3
                                    }""")))
            @Valid @RequestBody CarritoDTO carritoDTO) {
        Carrito guardado = carritoService.save(carritoMapper.toEntity(carritoDTO));
        EntityModel<CarritoDTO> modelo = assembler.toModel(guardado);
        URI location = modelo.getRequiredLink("self").toUri();
        return ResponseEntity.created(location).body(modelo);
    }

    @Operation(summary = "Actualizar item del carrito",
            description = "Actualiza un item existente del carrito identificado por su ID. Los datos "
                    + "se validan desde el origen.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item del carrito actualizado correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = CarritoDTO.class))),
            @ApiResponse(responseCode = "404", description = "Item del carrito no encontrado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<CarritoDTO>> actualizarCarrito(
            @Parameter(description = "Identificador del item del carrito a actualizar", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody CarritoDTO carritoDTO) {
        Carrito existente = carritoService.findById(id);
        if (existente != null) {
            Carrito carrito = carritoMapper.toEntity(carritoDTO);
            carrito.setId(id);
            return ResponseEntity.ok(assembler.toModel(carritoService.save(carrito)));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar producto del carrito",
            description = "Elimina un item del carrito de compras por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Item del carrito eliminado (sin contenido)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Item del carrito no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProductoDelCarrito(
            @Parameter(description = "Identificador del item del carrito a eliminar", example = "1", required = true)
            @PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            carritoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
