package com.minimarket.controller;

import com.minimarket.dto.CategoriaDTO;
import com.minimarket.entity.Categoria;
import com.minimarket.mapper.CategoriaMapper;
import com.minimarket.service.CategoriaService;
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
@RequestMapping("/api/categorias")
@Tag(name = "Categorias", description = "Gestion de las categorias que agrupan los productos del catalogo.")
@SecurityRequirement(name = "autenticacionBearer")
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final CategoriaMapper categoriaMapper;

    public CategoriaController(CategoriaService categoriaService,
                              CategoriaMapper categoriaMapper) {
        this.categoriaService = categoriaService;
        this.categoriaMapper = categoriaMapper;
    }

    @Operation(summary = "Listar categorias",
            description = "Obtiene la lista completa de categorias que agrupan los productos de MiniMarket Plus.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de categorias obtenida correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping
    public List<CategoriaDTO> listarCategorias() {
        return categoriaService.findAll().stream()
                .map(categoriaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Obtener categoria por ID",
            description = "Devuelve la informacion detallada de una categoria segun su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaDTO> obtenerCategoriaPorId(
            @Parameter(description = "Identificador de la categoria", example = "1", required = true)
            @PathVariable Long id) {
        Categoria categoria = categoriaService.findById(id);
        return (categoria != null)
                ? ResponseEntity.ok(categoriaMapper.toDTO(categoria))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear categoria",
            description = "Registra una nueva categoria para agrupar los productos del catalogo de MiniMarket Plus. "
                    + "Los datos se validan desde el origen (Bean Validation). Devuelve 201 Created con la cabecera "
                    + "Location apuntando al recurso creado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoria creada correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<CategoriaDTO> guardarCategoria(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos de la categoria a crear",
                    content = @Content(examples = @ExampleObject(name = "Categoria nueva",
                            value = """
                                    {
                                      "nombre": "Abarrotes"
                                    }""")))
            @Valid @RequestBody CategoriaDTO categoriaDTO) {
        Categoria guardada = categoriaService.save(categoriaMapper.toEntity(categoriaDTO));
        CategoriaDTO dto = categoriaMapper.toDTO(guardada);
        // 201 Created + cabecera Location apuntando al recurso recien creado.
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.getId()).toUri();
        return ResponseEntity.created(location).body(dto);
    }

    @Operation(summary = "Actualizar categoria",
            description = "Actualiza los datos de una categoria existente identificada por su ID. "
                    + "Los datos se validan desde el origen.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria actualizada correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDTO> actualizarCategoria(
            @Parameter(description = "Identificador de la categoria a actualizar", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody CategoriaDTO categoriaDTO) {
        Categoria categoriaExistente = categoriaService.findById(id);
        if (categoriaExistente != null) {
            Categoria categoria = categoriaMapper.toEntity(categoriaDTO);
            categoria.setId(id);
            return ResponseEntity.ok(categoriaMapper.toDTO(categoriaService.save(categoria)));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar categoria",
            description = "Elimina una categoria del catalogo por su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoria eliminada (sin contenido)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(
            @Parameter(description = "Identificador de la categoria a eliminar", example = "1", required = true)
            @PathVariable Long id) {
        Categoria categoria = categoriaService.findById(id);
        if (categoria != null) {
            categoriaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
