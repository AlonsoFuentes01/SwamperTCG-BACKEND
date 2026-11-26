package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.MetodoEnvioController;
import com.example.swampertcg_backend.controller.MetodoPagoController;
import com.example.swampertcg_backend.controller.UsuarioController;
import com.example.swampertcg_backend.controller.VentaController;
import com.example.swampertcg_backend.model.Venta;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class VentaModelAssembler
        implements RepresentationModelAssembler<
            Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta venta) {
        return EntityModel.of(
            venta,
            linkTo(
                methodOn(VentaController.class)
                    .buscarPorId(venta.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(VentaController.class).listar(null)
            ).withRel("ventas"),
            linkTo(
                methodOn(UsuarioController.class)
                    .buscarPorId(venta.getUsuario().getId())
            ).withRel("usuario"),
            linkTo(
                methodOn(MetodoPagoController.class)
                    .buscarPorId(venta.getMetodoPago().getId())
            ).withRel("metodo-pago"),
            linkTo(
                methodOn(MetodoEnvioController.class)
                    .buscarPorId(venta.getMetodoEnvio().getId())
            ).withRel("metodo-envio")
        );
    }
}