package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestion del catalogo de productos de MiniMarket Plus.")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    /**
     * Envuelve un Producto en un EntityModel agregando los enlaces HATEOAS:
     * self (el propio producto), coleccion (todos los productos) y su subrecurso
     * categoria. Estos enlaces permiten al cliente navegar la API sin conocer las
     * rutas de antemano.
     */
    private EntityModel<Producto> toModel(Producto producto) {
        return EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(ProductoController.class).obtenerCategoriaDelProducto(producto.getId())).withRel("categoria"));
    }

    @Operation(summary = "Listar productos",
            description = "Obtiene la lista completa de productos del catalogo, cada uno con sus enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos obtenida correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public CollectionModel<EntityModel<Producto>> listarProductos() {
        List<EntityModel<Producto>> productos = productoService.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        // La coleccion incluye su propio enlace self para poder autodescubrirse.
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
    }

    @Operation(summary = "Obtener producto por ID",
            description = "Devuelve la informacion detallada de un producto segun su identificador, "
                    + "con enlaces HATEOAS a si mismo, a la coleccion y a su categoria.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "Identificador del producto", example = "1", required = true)
            @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        return (producto != null) ? ResponseEntity.ok(toModel(producto)) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear producto",
            description = "Registra un nuevo producto en el catalogo. Requiere una categoria existente. "
                    + "Devuelve el producto creado con sus enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto creado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PostMapping
    public EntityModel<Producto> guardarProducto(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del producto a crear",
                    content = @Content(examples = @ExampleObject(name = "Producto nuevo",
                            value = """
                                    {
                                      "nombre": "Leche 1L",
                                      "precio": 1200.0,
                                      "stock": 30,
                                      "categoria": { "id": 1 }
                                    }""")))
            @RequestBody Producto producto) {
        return toModel(productoService.save(producto));
    }

    @Operation(summary = "Actualizar producto",
            description = "Actualiza los datos de un producto existente identificado por su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "Identificador del producto a actualizar", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody Producto producto) {
        Producto productoExistente = productoService.findById(id);
        if (productoExistente != null) {
            producto.setId(id);
            return ResponseEntity.ok(toModel(productoService.save(producto)));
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
    // Subrecurso: categoria del producto (desafio de la guia de la Semana 8).
    // La categoria se expone como subrecurso navegable del producto y se
    // devuelve con enlaces HATEOAS al propio producto y a la coleccion.
    // ------------------------------------------------------------------

    @Operation(summary = "Obtener la categoria de un producto",
            description = "Devuelve la categoria asociada a un producto, expuesta como subrecurso "
                    + "navegable con enlaces HATEOAS (desafio HATEOAS de la Semana 8).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria del producto encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Categoria.class))),
            @ApiResponse(responseCode = "404", description = "Producto o categoria no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/{id}/categoria")
    public ResponseEntity<EntityModel<Categoria>> obtenerCategoriaDelProducto(
            @Parameter(description = "Identificador del producto", example = "1", required = true)
            @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null || producto.getCategoria() == null) {
            return ResponseEntity.notFound().build();
        }
        EntityModel<Categoria> modelo = EntityModel.of(producto.getCategoria(),
                linkTo(methodOn(ProductoController.class).obtenerCategoriaDelProducto(id)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withRel("producto"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
        return ResponseEntity.ok(modelo);
    }
}
