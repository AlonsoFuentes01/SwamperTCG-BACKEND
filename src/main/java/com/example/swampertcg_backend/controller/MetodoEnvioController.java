package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.MetodoEnvioModelAssembler;
import com.example.swampertcg_backend.model.MetodoEnvio;
import com.example.swampertcg_backend.services.MetodoEnvioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/metodos-envio")
@RequiredArgsConstructor
public class MetodoEnvioController {

    private final MetodoEnvioService metodoEnvioService;
    private final MetodoEnvioModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<MetodoEnvio>> listar() {
        List<EntityModel<MetodoEnvio>> metodos =
            metodoEnvioService.listar()
                .stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
            metodos,
            linkTo(
                methodOn(MetodoEnvioController.class).listar()
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<MetodoEnvio> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(metodoEnvioService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<MetodoEnvio>> crear(
            @Valid @RequestBody MetodoEnvio datos) {

        MetodoEnvio creado = metodoEnvioService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(MetodoEnvioController.class)
                        .buscarPorId(creado.getId())
                ).toUri()
            )
            .body(assembler.toModel(creado));
    }

    @PutMapping("/{id}")
    public EntityModel<MetodoEnvio> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MetodoEnvio datos) {

        return assembler.toModel(
            metodoEnvioService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        metodoEnvioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}