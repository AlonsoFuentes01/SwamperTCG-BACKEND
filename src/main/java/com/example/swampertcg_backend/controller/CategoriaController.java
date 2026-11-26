package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.CategoriaModelAssembler;
import com.example.swampertcg_backend.model.Categoria;
import com.example.swampertcg_backend.services.CategoriaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final CategoriaModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Categoria>> listar() {
        List<EntityModel<Categoria>> categorias =
            categoriaService.listar()
                .stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
            categorias,
            linkTo(
                methodOn(CategoriaController.class).listar()
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Categoria> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(categoriaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<Categoria>> crear(
            @Valid @RequestBody Categoria datos) {

        Categoria creada = categoriaService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(CategoriaController.class)
                        .buscarPorId(creada.getId())
                ).toUri()
            )
            .body(assembler.toModel(creada));
    }

    @PutMapping("/{id}")
    public EntityModel<Categoria> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Categoria datos) {

        return assembler.toModel(
            categoriaService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}