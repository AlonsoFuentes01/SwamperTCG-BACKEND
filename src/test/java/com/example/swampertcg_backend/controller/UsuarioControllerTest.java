package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.UsuarioModelAssembler;
import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.services.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import(UsuarioModelAssembler.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    private Usuario crearUsuario() {
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("CLIENTE");

        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setNombre("Alonso");
        usuario.setCorreo("alonso@example.com");
        usuario.setPasswordHash("valor-interno-de-prueba");
        usuario.setRol(rol);

        return usuario;
    }

    @Test
    void debeBuscarUsuarioConEnlacesHateoas() throws Exception {
        when(usuarioService.buscarPorId(2L))
            .thenReturn(crearUsuario());

        mockMvc.perform(get("/api/usuarios/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.nombre").value("Alonso"))
            .andExpect(jsonPath("$.correo")
                .value("alonso@example.com"))
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/usuarios/2")))
            .andExpect(jsonPath("$._links.usuarios.href")
                .value(endsWith("/api/usuarios")))
            .andExpect(jsonPath("$._links.rol.href")
                .value(endsWith("/api/roles/1")));
    }

    @Test
    void noDebeExponerLaContrasena() throws Exception {
        when(usuarioService.buscarPorId(2L))
            .thenReturn(crearUsuario());

        mockMvc.perform(get("/api/usuarios/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.passwordHash").doesNotExist())
            .andExpect(content().string(
                not(containsString("valor-interno-de-prueba"))
            ));
    }

    @Test
    void debeDevolver404SiNoExiste() throws Exception {
        when(usuarioService.buscarPorId(999L))
            .thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));

        mockMvc.perform(get("/api/usuarios/999"))
            .andExpect(status().isNotFound());
    }
}