package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.VentaModelAssembler;
import com.example.swampertcg_backend.dto.ActualizarEstadoVentaRequest;
import com.example.swampertcg_backend.dto.CrearVentaRequest;
import com.example.swampertcg_backend.model.Venta;
import com.example.swampertcg_backend.services.VentaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;
    private final VentaModelAssembler assembler;

    @PostMapping
    public ResponseEntity<Venta> crear(
            @Valid @RequestBody CrearVentaRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        Venta creada = ventaService.crearVenta(jwt.getSubject(), request);
        return ResponseEntity
            .created(URI.create("/api/ventas/mias/" + creada.getId()))
            .body(creada);
    }

    @GetMapping("/mias")
    public List<Venta> listarMias(@AuthenticationPrincipal Jwt jwt) {
        return ventaService.listarPorCorreoUsuario(jwt.getSubject());
    }

    @GetMapping("/mias/{id}")
    public Venta buscarMia(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ventaService.buscarPorIdDeUsuario(id, jwt.getSubject());
    }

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

    @PatchMapping("/{id}/estado")
    public EntityModel<Venta> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoVentaRequest request) {
        return assembler.toModel(
            ventaService.actualizarEstado(id, request.estado())
        );
    }
}
