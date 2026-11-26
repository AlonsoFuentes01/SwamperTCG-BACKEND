package com.example.swampertcg_backend.assembler;

import com.example.swampertcg_backend.model.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class RolModelAssemblerTest {

    private final RolModelAssembler assembler =
        new RolModelAssembler();

    @Test
    void debeConservarLosDatosDelRol() {
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("CLIENTE");

        EntityModel<Rol> resultado = assembler.toModel(rol);

        assertNotNull(resultado.getContent());
        assertEquals(1L, resultado.getContent().getId());
        assertEquals("CLIENTE", resultado.getContent().getNombre());
    }

    @Test
    void debeAgregarEnlacesAlRolYAlListado() {
        Rol rol = new Rol();
        rol.setId(7L);
        rol.setNombre("ADMINISTRADOR");

        EntityModel<Rol> resultado = assembler.toModel(rol);

        assertTrue(resultado.hasLink("self"));
        assertTrue(resultado.hasLink("roles"));

        assertTrue(
            resultado.getRequiredLink("self")
                .getHref()
                .endsWith("/api/roles/7")
        );

        assertTrue(
            resultado.getRequiredLink("roles")
                .getHref()
                .endsWith("/api/roles")
        );
    }
}
