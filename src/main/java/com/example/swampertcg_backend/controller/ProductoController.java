package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.ProductoModelAssembler;
import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.services.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;
    private final ProductoModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Producto>> listar(
            @RequestParam(required = false) String nombre) {

        List<EntityModel<Producto>> productos =
            productoService.buscarPorNombre(nombre)
                .stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
            productos,
            linkTo(
                methodOn(ProductoController.class).listar(nombre)
            ).withSelfRel()
        );
    }

    @GetMapping("/destacados")
    public CollectionModel<EntityModel<Producto>> listarDestacados() {
        List<EntityModel<Producto>> productos =
            productoService.listarDestacados()
                .stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
            productos,
            linkTo(
                methodOn(ProductoController.class).listarDestacados()
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Producto> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(productoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<Producto>> crear(
            @Valid @RequestBody Producto datos) {

        Producto creado = productoService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(ProductoController.class)
                        .buscarPorId(creado.getId())
                ).toUri()
            )
            .body(assembler.toModel(creado));
    }

    @PutMapping("/{id}")
    public EntityModel<Producto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Producto datos) {

        return assembler.toModel(
            productoService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}