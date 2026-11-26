package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.RolController;
import com.example.swampertcg_backend.model.Rol;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class RolModelAssembler
        implements RepresentationModelAssembler<Rol, EntityModel<Rol>> {

    @Override
    public EntityModel<Rol> toModel(Rol rol) {
        return EntityModel.of(
            rol,
            linkTo(
                methodOn(RolController.class).buscarPorId(rol.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(RolController.class).listar()
            ).withRel("roles")
        );
    }
}