package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.RegionModelAssembler;
import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.services.RegionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/regiones")
@RequiredArgsConstructor
public class RegionController {

    private final RegionService regionService;
    private final RegionModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Region>> listar() {
        List<EntityModel<Region>> regiones = regionService.listar()
            .stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            regiones,
            linkTo(
                methodOn(RegionController.class).listar()
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Region> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(regionService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<Region>> crear(
            @Valid @RequestBody Region datos) {

        Region creada = regionService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(RegionController.class)
                        .buscarPorId(creada.getId())
                ).toUri()
            )
            .body(assembler.toModel(creada));
    }

    @PutMapping("/{id}")
    public EntityModel<Region> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Region datos) {

        return assembler.toModel(
            regionService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        regionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}