package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.MetodoPagoController;
import com.example.swampertcg_backend.model.MetodoPago;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class MetodoPagoModelAssembler
        implements RepresentationModelAssembler<
            MetodoPago, EntityModel<MetodoPago>> {

    @Override
    public EntityModel<MetodoPago> toModel(MetodoPago metodoPago) {
        return EntityModel.of(
            metodoPago,
            linkTo(
                methodOn(MetodoPagoController.class)
                    .buscarPorId(metodoPago.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(MetodoPagoController.class).listar()
            ).withRel("metodos-pago")
        );
    }
}