package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.RolModelAssembler;
import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.services.RolService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolController {

    private final RolService rolService;
    private final RolModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Rol>> listar() {
        List<EntityModel<Rol>> roles = rolService.listar()
            .stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            roles,
            linkTo(
                methodOn(RolController.class).listar()
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Rol> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(rolService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<Rol>> crear(
            @Valid @RequestBody Rol datos) {

        Rol creado = rolService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(RolController.class)
                        .buscarPorId(creado.getId())
                ).toUri()
            )
            .body(assembler.toModel(creado));
    }

    @PutMapping("/{id}")
    public EntityModel<Rol> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Rol datos) {

        return assembler.toModel(
            rolService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        rolService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}