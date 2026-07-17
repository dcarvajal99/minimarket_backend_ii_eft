package com.minimarket.controller;

import com.minimarket.dto.CategoriaDTO;
import com.minimarket.dto.ProductoDTO;
import com.minimarket.entity.Producto;
import com.minimarket.hateoas.CategoriaSubrecursoAssembler;
import com.minimarket.hateoas.ProductoModelAssembler;
import com.minimarket.mapper.ProductoMapper;
import com.minimarket.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestion del catalogo de productos de MiniMarket Plus.")
@SecurityRequirement(name = "autenticacionBearer")
public class ProductoController {

    private final ProductoService productoService;
    private final ProductoMapper productoMapper;
    private final ProductoModelAssembler assembler;
    private final CategoriaSubrecursoAssembler categoriaAssembler;

    public ProductoController(ProductoService productoService,
                              ProductoMapper productoMapper,
                              ProductoModelAssembler assembler,
                              CategoriaSubrecursoAssembler categoriaAssembler) {
        this.productoService = productoService;
        this.productoMapper = productoMapper;
        this.assembler = assembler;
        this.categoriaAssembler = categoriaAssembler;
    }

    @Operation(summary = "Listar productos",
            description = "Obtiene la lista completa de productos del catalogo en formato HAL, "
                    + "cada uno con sus enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos obtenida correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public CollectionModel<EntityModel<ProductoDTO>> listarProductos() {
        List<EntityModel<ProductoDTO>> productos = productoService.findAll().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
    }

    @Operation(summary = "Obtener producto por ID",
            description = "Devuelve un producto segun su identificador, en formato HAL, con enlaces "
                    + "HATEOAS a si mismo, a la coleccion y a su categoria.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<ProductoDTO>> obtenerProductoPorId(
            @Parameter(description = "Identificador del producto", example = "1", required = true)
            @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        return (producto != null)
                ? ResponseEntity.ok(assembler.toModel(producto))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear producto",
            description = "Registra un nuevo producto en el catalogo. Los datos se validan desde el "
                    + "origen (Bean Validation). Devuelve 201 Created con la cabecera Location y el "
                    + "recurso creado en formato HAL.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<ProductoDTO>> guardarProducto(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del producto a crear",
                    content = @Content(examples = @ExampleObject(name = "Producto nuevo",
                            value = """
                                    {
                                      "nombre": "Leche 1L",
                                      "precio": 1200.0,
                                      "stock": 30,
                                      "categoriaId": 1
                                    }""")))
            @Valid @RequestBody ProductoDTO productoDTO) {
        Producto guardado = productoService.save(productoMapper.toEntity(productoDTO));
        EntityModel<ProductoDTO> modelo = assembler.toModel(guardado);
        URI location = modelo.getRequiredLink("self").toUri();
        // 201 Created + cabecera Location apuntando al recurso recien creado.
        return ResponseEntity.created(location).body(modelo);
    }

    @Operation(summary = "Actualizar producto",
            description = "Actualiza los datos de un producto existente identificado por su ID. "
                    + "Los datos se validan desde el origen.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<ProductoDTO>> actualizarProducto(
            @Parameter(description = "Identificador del producto a actualizar", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ProductoDTO productoDTO) {
        Producto productoExistente = productoService.findById(id);
        if (productoExistente != null) {
            Producto producto = productoMapper.toEntity(productoDTO);
            producto.setId(id);
            return ResponseEntity.ok(assembler.toModel(productoService.save(producto)));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar producto",
            description = "Elimina un producto del catalogo por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado (sin contenido)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Identificador del producto a eliminar", example = "1", required = true)
            @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto != null) {
            productoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ------------------------------------------------------------------
    // Subrecurso: categoria del producto (desafio HATEOAS de la Semana 8).
    // ------------------------------------------------------------------

    @Operation(summary = "Obtener la categoria de un producto",
            description = "Devuelve la categoria asociada a un producto, expuesta como subrecurso "
                    + "navegable en formato HAL con enlaces HATEOAS (self, producto, productos).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria del producto encontrada",
                    content = @Content(mediaType = MediaTypes.HAL_JSON_VALUE,
                            schema = @Schema(implementation = CategoriaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Producto o categoria no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping(value = "/{id}/categoria", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<CategoriaDTO>> obtenerCategoriaDelProducto(
            @Parameter(description = "Identificador del producto", example = "1", required = true)
            @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null || producto.getCategoria() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(categoriaAssembler.toModel(id, producto.getCategoria()));
    }
}
