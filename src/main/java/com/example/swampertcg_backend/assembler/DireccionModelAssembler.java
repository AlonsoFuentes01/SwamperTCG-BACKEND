package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.ComunaController;
import com.example.swampertcg_backend.controller.DireccionController;
import com.example.swampertcg_backend.controller.UsuarioController;
import com.example.swampertcg_backend.model.Direccion;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class DireccionModelAssembler
        implements RepresentationModelAssembler<
            Direccion, EntityModel<Direccion>> {

    @Override
    public EntityModel<Direccion> toModel(Direccion direccion) {
        return EntityModel.of(
            direccion,
            linkTo(
                methodOn(DireccionController.class)
                    .buscarPorId(direccion.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(DireccionController.class).listar(null)
            ).withRel("direcciones"),
            linkTo(
                methodOn(UsuarioController.class)
                    .buscarPorId(direccion.getUsuario().getId())
            ).withRel("usuario"),
            linkTo(
                methodOn(ComunaController.class)
                    .buscarPorId(direccion.getComuna().getId())
            ).withRel("comuna")
        );
    }
}