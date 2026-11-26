package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.ProductoCategoriaModelAssembler;
import com.example.swampertcg_backend.model.ProductoCategoria;
import com.example.swampertcg_backend.services.ProductoCategoriaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/producto-categorias")
@RequiredArgsConstructor
public class ProductoCategoriaController {

    private final ProductoCategoriaService productoCategoriaService;
    private final ProductoCategoriaModelAssembler assembler;

    public record AsignacionRequest(
        @NotNull @Positive Long productoId,
        @NotNull @Positive Long categoriaId
    ) {
    }

    @GetMapping
    public CollectionModel<EntityModel<ProductoCategoria>> listar(
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long categoriaId) {

        if (productoId != null && categoriaId != null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Filtra por producto o por categoría, uno a la vez"
            );
        }

        List<ProductoCategoria> relaciones;

        if (productoId != null) {
            relaciones = productoCategoriaService
                .listarPorProducto(productoId);
        } else if (categoriaId != null) {
            relaciones = productoCategoriaService
                .listarPorCategoria(categoriaId);
        } else {
            relaciones = productoCategoriaService.listar();
        }

        List<EntityModel<ProductoCategoria>> recursos =
            relaciones.stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
            recursos,
            linkTo(
                methodOn(ProductoCategoriaController.class)
                    .listar(productoId, categoriaId)
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<ProductoCategoria> buscarPorId(
            @PathVariable Long id) {

        return assembler.toModel(
            productoCategoriaService.buscarPorId(id)
        );
    }

    @PostMapping
    public ResponseEntity<EntityModel<ProductoCategoria>> asignar(
            @Valid @RequestBody AsignacionRequest datos) {

        ProductoCategoria creada = productoCategoriaService.asignar(
            datos.productoId(),
            datos.categoriaId()
        );

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(ProductoCategoriaController.class)
                        .buscarPorId(creada.getId())
                ).toUri()
            )
            .body(assembler.toModel(creada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoCategoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}