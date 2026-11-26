package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.DetalleVentaModelAssembler;
import com.example.swampertcg_backend.model.DetalleVenta;
import com.example.swampertcg_backend.services.DetalleVentaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/detalles-venta")
@RequiredArgsConstructor
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;
    private final DetalleVentaModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<DetalleVenta>> listar(
            @RequestParam(required = false) Long ventaId) {

        List<DetalleVenta> detalles = ventaId == null
            ? detalleVentaService.listar()
            : detalleVentaService.listarPorVenta(ventaId);

        List<EntityModel<DetalleVenta>> recursos = detalles.stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            recursos,
            linkTo(
                methodOn(DetalleVentaController.class).listar(ventaId)
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<DetalleVenta> buscarPorId(
            @PathVariable Long id) {

        return assembler.toModel(
            detalleVentaService.buscarPorId(id)
        );
    }
}