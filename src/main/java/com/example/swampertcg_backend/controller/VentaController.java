package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.VentaModelAssembler;
import com.example.swampertcg_backend.model.Venta;
import com.example.swampertcg_backend.services.VentaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;
    private final VentaModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Venta>> listar(
            @RequestParam(required = false) Long usuarioId) {

        List<Venta> ventas = usuarioId == null
            ? ventaService.listar()
            : ventaService.listarPorUsuario(usuarioId);

        List<EntityModel<Venta>> recursos = ventas.stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            recursos,
            linkTo(
                methodOn(VentaController.class).listar(usuarioId)
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Venta> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(ventaService.buscarPorId(id));
    }
}