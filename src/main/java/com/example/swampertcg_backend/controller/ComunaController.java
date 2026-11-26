package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.ComunaModelAssembler;
import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.services.ComunaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/comunas")
@RequiredArgsConstructor
public class ComunaController {

    private final ComunaService comunaService;
    private final ComunaModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Comuna>> listar(
            @RequestParam(required = false) Long regionId) {

        List<Comuna> comunas = regionId == null
            ? comunaService.listar()
            : comunaService.listarPorRegion(regionId);

        List<EntityModel<Comuna>> recursos = comunas.stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            recursos,
            linkTo(
                methodOn(ComunaController.class).listar(regionId)
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Comuna> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(comunaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<Comuna>> crear(
            @Valid @RequestBody Comuna datos) {

        Comuna creada = comunaService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(ComunaController.class)
                        .buscarPorId(creada.getId())
                ).toUri()
            )
            .body(assembler.toModel(creada));
    }

    @PutMapping("/{id}")
    public EntityModel<Comuna> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Comuna datos) {

        return assembler.toModel(
            comunaService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        comunaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}