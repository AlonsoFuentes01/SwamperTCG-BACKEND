package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.CategoriaController;
import com.example.swampertcg_backend.model.Categoria;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class CategoriaModelAssembler
        implements RepresentationModelAssembler<
            Categoria, EntityModel<Categoria>> {

    @Override
    public EntityModel<Categoria> toModel(Categoria categoria) {
        return EntityModel.of(
            categoria,
            linkTo(
                methodOn(CategoriaController.class)
                    .buscarPorId(categoria.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(CategoriaController.class).listar()
            ).withRel("categorias")
        );
    }
}