package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.RolModelAssembler;
import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.services.RolService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RolController.class)
@Import(RolModelAssembler.class)
class RolControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RolService rolService;

    @Test
    void debeBuscarRolConEnlacesHateoas() throws Exception {
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("CLIENTE");

        when(rolService.buscarPorId(1L)).thenReturn(rol);

        mockMvc.perform(get("/api/roles/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nombre").value("CLIENTE"))
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/roles/1")))
            .andExpect(jsonPath("$._links.roles.href")
                .value(endsWith("/api/roles")));
    }

    @Test
    void debeCrearRolYDevolver201() throws Exception {
        Rol creado = new Rol();
        creado.setId(2L);
        creado.setNombre("ADMINISTRADOR");

        when(rolService.crear(any(Rol.class))).thenReturn(creado);

        mockMvc.perform(post("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": "ADMINISTRADOR"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location", endsWith("/api/roles/2")))
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/roles/2")));

        verify(rolService).crear(any(Rol.class));
    }

    @Test
    void debeRechazarNombreVacio() throws Exception {
        mockMvc.perform(post("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": ""
                    }
                    """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(rolService);
    }

    @Test
    void debeDevolver404SiNoExiste() throws Exception {
        when(rolService.buscarPorId(999L))
            .thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Rol no encontrado"
            ));

        mockMvc.perform(get("/api/roles/999"))
            .andExpect(status().isNotFound());
    }
}