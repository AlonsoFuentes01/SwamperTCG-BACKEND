package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.controller.ImagenController;
import com.example.swampertcg_backend.controller.ProductoController;
import com.example.swampertcg_backend.model.Imagen;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class ImagenModelAssembler
        implements RepresentationModelAssembler<
            Imagen, EntityModel<Imagen>> {

    @Override
    public EntityModel<Imagen> toModel(Imagen imagen) {
        return EntityModel.of(
            imagen,
            linkTo(
                methodOn(ImagenController.class)
                    .buscarPorId(imagen.getId())
            ).withSelfRel(),
            linkTo(
                methodOn(ImagenController.class).listar(null)
            ).withRel("imagenes"),
            linkTo(
                methodOn(ProductoController.class)
                    .buscarPorId(imagen.getProducto().getId())
            ).withRel("producto")
        );
    }
}