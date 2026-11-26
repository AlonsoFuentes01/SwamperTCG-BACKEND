package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.ProductoController;
import com.example.swampertcg_backend.model.Producto;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class ProductoModelAssembler
        implements RepresentationModelAssembler<
            Producto, EntityModel<Producto>> {

    @Override
    public EntityModel<Producto> toModel(Producto producto) {
        return EntityModel.of(
            producto,
            linkTo(
                methodOn(ProductoController.class)
                    .buscarPorId(producto.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(ProductoController.class).listar(null)
            ).withRel("productos"),
            linkTo(
                methodOn(ProductoController.class).listarDestacados()
            ).withRel("destacados")
        );
    }
}