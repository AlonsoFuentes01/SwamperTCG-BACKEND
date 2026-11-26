package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.MetodoPagoModelAssembler;
import com.example.swampertcg_backend.model.MetodoPago;
import com.example.swampertcg_backend.services.MetodoPagoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/metodos-pago")
@RequiredArgsConstructor
public class MetodoPagoController {

    private final MetodoPagoService metodoPagoService;
    private final MetodoPagoModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<MetodoPago>> listar() {
        List<EntityModel<MetodoPago>> metodos =
            metodoPagoService.listar()
                .stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
            metodos,
            linkTo(
                methodOn(MetodoPagoController.class).listar()
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<MetodoPago> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(metodoPagoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<MetodoPago>> crear(
            @Valid @RequestBody MetodoPago datos) {

        MetodoPago creado = metodoPagoService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(MetodoPagoController.class)
                        .buscarPorId(creado.getId())
                ).toUri()
            )
            .body(assembler.toModel(creado));
    }

    @PutMapping("/{id}")
    public EntityModel<MetodoPago> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MetodoPago datos) {

        return assembler.toModel(
            metodoPagoService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        metodoPagoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}