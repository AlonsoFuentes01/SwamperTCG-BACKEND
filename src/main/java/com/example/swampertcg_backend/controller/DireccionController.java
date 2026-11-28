package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.DireccionModelAssembler;
import com.example.swampertcg_backend.dto.CrearDireccionRequest;
import com.example.swampertcg_backend.model.Direccion;
import com.example.swampertcg_backend.services.DireccionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/direcciones")
@RequiredArgsConstructor
public class DireccionController {

    private final DireccionService direccionService;
    private final DireccionModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Direccion>> listar(
            @RequestParam(required = false) Long usuarioId) {

        List<Direccion> direcciones = usuarioId == null
            ? direccionService.listar()
            : direccionService.listarPorUsuario(usuarioId);

        List<EntityModel<Direccion>> recursos = direcciones.stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            recursos,
            linkTo(
                methodOn(DireccionController.class).listar(usuarioId)
            ).withSelfRel()
        );
    }

    @GetMapping("/mias")
    public List<Direccion> listarMias(@AuthenticationPrincipal Jwt jwt) {
        return direccionService.listarPorCorreoUsuario(jwt.getSubject());
    }

    @GetMapping("/mias/{id}")
    public Direccion buscarMia(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return direccionService.buscarPropia(id, jwt.getSubject());
    }

    @PostMapping("/mias")
    public ResponseEntity<Direccion> crearMia(
            @Valid @RequestBody CrearDireccionRequest datos,
            @AuthenticationPrincipal Jwt jwt) {
        Direccion creada = direccionService.crearParaUsuario(jwt.getSubject(), datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/mias/{id}")
    public Direccion actualizarMia(
            @PathVariable Long id,
            @Valid @RequestBody CrearDireccionRequest datos,
            @AuthenticationPrincipal Jwt jwt) {
        return direccionService.actualizarPropia(id, jwt.getSubject(), datos);
    }

    @DeleteMapping("/mias/{id}")
    public ResponseEntity<Void> eliminarMia(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        direccionService.eliminarPropia(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public EntityModel<Direccion> buscarPorId(@PathVariable Long id) {
        return assembler.toModel(direccionService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EntityModel<Direccion>> crear(
            @Valid @RequestBody Direccion datos) {

        Direccion creada = direccionService.crear(datos);

        return ResponseEntity
            .created(
                linkTo(
                    methodOn(DireccionController.class)
                        .buscarPorId(creada.getId())
                ).toUri()
            )
            .body(assembler.toModel(creada));
    }

    @PutMapping("/{id}")
    public EntityModel<Direccion> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Direccion datos) {

        return assembler.toModel(
            direccionService.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        direccionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

