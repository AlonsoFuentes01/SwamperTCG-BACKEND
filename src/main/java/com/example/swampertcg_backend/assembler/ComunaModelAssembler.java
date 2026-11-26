package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.ComunaController;
import com.example.swampertcg_backend.controller.RegionController;
import com.example.swampertcg_backend.model.Comuna;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class ComunaModelAssembler
        implements RepresentationModelAssembler<Comuna, EntityModel<Comuna>> {

    @Override
    public EntityModel<Comuna> toModel(Comuna comuna) {
        return EntityModel.of(
            comuna,
            linkTo(
                methodOn(ComunaController.class)
                    .buscarPorId(comuna.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(ComunaController.class).listar(null)
            ).withRel("comunas"),
            linkTo(
                methodOn(RegionController.class)
                    .buscarPorId(comuna.getRegion().getId())
            ).withRel("region")
        );
    }
}