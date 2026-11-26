package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.MetodoEnvioController;
import com.example.swampertcg_backend.model.MetodoEnvio;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class MetodoEnvioModelAssembler
        implements RepresentationModelAssembler<
            MetodoEnvio, EntityModel<MetodoEnvio>> {

    @Override
    public EntityModel<MetodoEnvio> toModel(MetodoEnvio metodoEnvio) {
        return EntityModel.of(
            metodoEnvio,
            linkTo(
                methodOn(MetodoEnvioController.class)
                    .buscarPorId(metodoEnvio.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(MetodoEnvioController.class).listar()
            ).withRel("metodos-envio")
        );
    }
}