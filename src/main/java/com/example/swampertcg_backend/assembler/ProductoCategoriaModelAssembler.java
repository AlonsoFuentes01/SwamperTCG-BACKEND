package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.CategoriaController;
import com.example.swampertcg_backend.controller.ProductoCategoriaController;
import com.example.swampertcg_backend.controller.ProductoController;
import com.example.swampertcg_backend.model.ProductoCategoria;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class ProductoCategoriaModelAssembler
        implements RepresentationModelAssembler<
            ProductoCategoria, EntityModel<ProductoCategoria>> {

    @Override
    public EntityModel<ProductoCategoria> toModel(
            ProductoCategoria relacion) {

        return EntityModel.of(
            relacion,
            linkTo(
                methodOn(ProductoCategoriaController.class)
                    .buscarPorId(relacion.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(ProductoCategoriaController.class)
                    .listar(null, null)
            ).withRel("producto-categorias"),
            linkTo(
                methodOn(ProductoController.class)
                    .buscarPorId(relacion.getProducto().getId())
            ).withRel("producto"),
            linkTo(
                methodOn(CategoriaController.class)
                    .buscarPorId(relacion.getCategoria().getId())
            ).withRel("categoria")
        );
    }
}
