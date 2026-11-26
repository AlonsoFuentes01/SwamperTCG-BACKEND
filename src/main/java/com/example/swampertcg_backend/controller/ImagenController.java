package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.ImagenModelAssembler;
import com.example.swampertcg_backend.model.Imagen;
import com.example.swampertcg_backend.services.ImagenService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/imagenes")
@RequiredArgsConstructor
public class ImagenController {

    private final ImagenService imagenService;
    private final ImagenModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Imagen>> listar(
            @RequestParam(required = false) Long productoId) {

        List<Imagen> imagenes = productoId == null
            ? imagenService.listar()
            : imagenService.listarPorProducto(productoId);

        List<EntityModel<Imagen>> recursos = imagenes.stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            recursos,
            linkTo(
                methodOn(ImagenController.class).listar(productoId)
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Imagen> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(imagenService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<Imagen>> crear(
            @Valid @RequestBody Imagen datos) {

        Imagen creada = imagenService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(ImagenController.class)
                        .buscarPorId(creada.getId())
                ).toUri()
            )
            .body(assembler.toModel(creada));
    }

    @PutMapping("/{id}")
    public EntityModel<Imagen> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Imagen datos) {

        return assembler.toModel(
            imagenService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        imagenService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}