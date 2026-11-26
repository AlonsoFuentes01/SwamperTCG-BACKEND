package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.ComunaModelAssembler;
import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.services.ComunaService;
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

@WebMvcTest(ComunaController.class)
@Import(ComunaModelAssembler.class)
class ComunaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComunaService comunaService;

    private Comuna crearComuna() {
        Region region = new Region();
        region.setId(1L);
        region.setNombre("Metropolitana");

        Comuna comuna = new Comuna();
        comuna.setId(2L);
        comuna.setNombre("Santiago");
        comuna.setRegion(region);

        return comuna;
    }

    @Test
    void debeBuscarComunaConEnlacesHateoas() throws Exception {
        when(comunaService.buscarPorId(2L)).thenReturn(crearComuna());

        mockMvc.perform(get("/api/comunas/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Santiago"))
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/comunas/2")))
            .andExpect(jsonPath("$._links.comunas.href")
                .value(endsWith("/api/comunas{?regionId}")))
            .andExpect(jsonPath("$._links.comunas.templated")
                .value(true))
            .andExpect(jsonPath("$._links.region.href")
                .value(endsWith("/api/regiones/1")));
    }

    @Test
    void debeFiltrarPorRegion() throws Exception {
        when(comunaService.listarPorRegion(1L))
            .thenReturn(List.of(crearComuna()));

        mockMvc.perform(get("/api/comunas")
                .param("regionId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/comunas?regionId=1")));

        verify(comunaService).listarPorRegion(1L);
        verify(comunaService, never()).listar();
    }

    @Test
    void debeCrearComunaYDevolver201() throws Exception {
        when(comunaService.crear(any(Comuna.class)))
            .thenReturn(crearComuna());

        mockMvc.perform(post("/api/comunas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": "Santiago",
                        "region": {
                            "id": 1
                        }
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location", endsWith("/api/comunas/2")))
            .andExpect(jsonPath("$.nombre").value("Santiago"));

        verify(comunaService).crear(any(Comuna.class));
    }

    @Test
    void debeRechazarComunaSinRegion() throws Exception {
        mockMvc.perform(post("/api/comunas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": "Santiago"
                    }
                    """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(comunaService);
    }

    @Test
    void debeDevolver404SiNoExiste() throws Exception {
        when(comunaService.buscarPorId(999L))
            .thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Comuna no encontrada"
            ));

        mockMvc.perform(get("/api/comunas/999"))
            .andExpect(status().isNotFound());
    }
}