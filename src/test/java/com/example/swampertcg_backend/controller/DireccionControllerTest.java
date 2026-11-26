package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.DireccionModelAssembler;
import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.model.Direccion;
import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.services.DireccionService;
import java.util.List;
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

@WebMvcTest(DireccionController.class)
@Import(DireccionModelAssembler.class)
class DireccionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DireccionService direccionService;

    private Direccion crearDireccion() {
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("CLIENTE");

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Alonso");
        usuario.setCorreo("alonso@example.com");
        usuario.setPasswordHash("hash-interno");
        usuario.setRol(rol);

        Region region = new Region();
        region.setId(13L);
        region.setNombre("Metropolitana");

        Comuna comuna = new Comuna();
        comuna.setId(2L);
        comuna.setNombre("Maipú");
        comuna.setRegion(region);

        Direccion direccion = new Direccion();
        direccion.setId(10L);
        direccion.setCalle("Av. Pajaritos");
        direccion.setNumero("1234");
        direccion.setDepartamento("402");
        direccion.setUsuario(usuario);
        direccion.setComuna(comuna);

        return direccion;
    }

    @Test
    void debeBuscarDireccionConEnlacesHateoas() throws Exception {
        when(direccionService.buscarPorId(10L)).thenReturn(crearDireccion());

        mockMvc.perform(get("/api/direcciones/10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.calle").value("Av. Pajaritos"))
            .andExpect(jsonPath("$.numero").value("1234"))
            .andExpect(jsonPath("$.departamento").value("402"))
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/direcciones/10")))
            .andExpect(jsonPath("$._links.direcciones.href")
                .value(endsWith("/api/direcciones{?usuarioId}")))
            .andExpect(jsonPath("$._links.direcciones.templated")
                .value(true))
            .andExpect(jsonPath("$._links.usuario.href")
                .value(endsWith("/api/usuarios/1")))
            .andExpect(jsonPath("$._links.comuna.href")
                .value(endsWith("/api/comunas/2")));
    }

    @Test
    void debeFiltrarPorUsuario() throws Exception {
        when(direccionService.listarPorUsuario(1L))
            .thenReturn(List.of(crearDireccion()));

        mockMvc.perform(get("/api/direcciones")
                .param("usuarioId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/direcciones?usuarioId=1")));

        verify(direccionService).listarPorUsuario(1L);
        verify(direccionService, never()).listar();
    }

    @Test
    void debeCrearDireccionYDevolver201() throws Exception {
        when(direccionService.crear(any(Direccion.class)))
            .thenReturn(crearDireccion());

        mockMvc.perform(post("/api/direcciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "calle": "Av. Pajaritos",
                        "numero": "1234",
                        "departamento": "402",
                        "usuario": { "id": 1 },
                        "comuna": { "id": 2 }
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location", endsWith("/api/direcciones/10")))
            .andExpect(jsonPath("$.calle").value("Av. Pajaritos"));

        verify(direccionService).crear(any(Direccion.class));
    }

    @Test
    void debeRechazarDireccionConDatosFaltantes() throws Exception {
        mockMvc.perform(post("/api/direcciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "calle": "Av. Pajaritos"
                    }
                    """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(direccionService);
    }

    @Test
    void debeDevolver404SiNoExiste() throws Exception {
        when(direccionService.buscarPorId(999L))
            .thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Dirección no encontrada"
            ));

        mockMvc.perform(get("/api/direcciones/999"))
            .andExpect(status().isNotFound());
    }
}