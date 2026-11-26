package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.RegionController;
import com.example.swampertcg_backend.model.Region;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class RegionModelAssembler
        implements RepresentationModelAssembler<Region, EntityModel<Region>> {

    @Override
    public EntityModel<Region> toModel(Region region) {
        return EntityModel.of(
            region,
            linkTo(
                methodOn(RegionController.class)
                    .buscarPorId(region.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(RegionController.class).listar()
            ).withRel("regiones")
        );
    }
}