package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.DetalleVentaController;
import com.example.swampertcg_backend.controller.ProductoController;
import com.example.swampertcg_backend.controller.VentaController;
import com.example.swampertcg_backend.model.DetalleVenta;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class DetalleVentaModelAssembler
        implements RepresentationModelAssembler<
            DetalleVenta, EntityModel<DetalleVenta>> {

    @Override
    public EntityModel<DetalleVenta> toModel(DetalleVenta detalle) {
        return EntityModel.of(
            detalle,
            linkTo(
                methodOn(DetalleVentaController.class)
                    .buscarPorId(detalle.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(DetalleVentaController.class).listar(null)
            ).withRel("detalles-venta"),
            linkTo(
                methodOn(VentaController.class)
                    .buscarPorId(detalle.getVenta().getId())
            ).withRel("venta"),
            linkTo(
                methodOn(ProductoController.class)
                    .buscarPorId(detalle.getProducto().getId())
            ).withRel("producto")
        );
    }
}