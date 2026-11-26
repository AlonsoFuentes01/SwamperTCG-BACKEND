package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.UsuarioModelAssembler;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.services.UsuarioService;

import jakarta.validation.Valid;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioModelAssembler assembler;

    @GetMapping
    public CollectionModel<EntityModel<Usuario>> listar() {

        List<EntityModel<Usuario>> usuarios = usuarioService.listar()
            .stream()
            .map(assembler::toModel)
            .toList();

        return CollectionModel.of(
            usuarios,
            linkTo(
                methodOn(UsuarioController.class).listar()
            ).withSelfRel()
        );
    }

    @GetMapping("/{id}")
    public EntityModel<Usuario> buscarPorId(@PathVariable Long id) {

        return assembler.toModel(
            usuarioService.buscarPorId(id)
        );
    }

    @PostMapping
    public ResponseEntity<EntityModel<Usuario>> crear(
            @Valid @RequestBody Usuario datos) {

        Usuario usuario = usuarioService.crear(datos);

        EntityModel<Usuario> modelo = assembler.toModel(usuario);

        return ResponseEntity.created(
            linkTo(
                methodOn(UsuarioController.class)
                    .buscarPorId(usuario.getId())
            ).toUri()
        ).body(modelo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> actualizar(
            @PathVariable Long id,
            @RequestBody Usuario datos) {

        Usuario usuario = usuarioService.actualizar(id, datos);

        return ResponseEntity.ok(
            assembler.toModel(usuario)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        usuarioService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}