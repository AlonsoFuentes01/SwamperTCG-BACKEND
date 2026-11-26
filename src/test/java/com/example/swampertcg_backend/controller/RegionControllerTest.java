package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.assembler.RegionModelAssembler;
import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.services.RegionService;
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

@WebMvcTest(RegionController.class)
@Import(RegionModelAssembler.class)
class RegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegionService regionService;

    @Test
    void debeBuscarRegionConEnlacesHateoas() throws Exception {
        Region region = new Region();
        region.setId(1L);
        region.setNombre("Metropolitana");

        when(regionService.buscarPorId(1L)).thenReturn(region);

        mockMvc.perform(get("/api/regiones/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nombre").value("Metropolitana"))
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/regiones/1")))
            .andExpect(jsonPath("$._links.regiones.href")
                .value(endsWith("/api/regiones")));
    }

    @Test
    void debeCrearRegionYDevolver201() throws Exception {
        Region creada = new Region();
        creada.setId(2L);
        creada.setNombre("Valparaíso");

        when(regionService.crear(any(Region.class))).thenReturn(creada);

        mockMvc.perform(post("/api/regiones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": "Valparaíso"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location", endsWith("/api/regiones/2")))
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$._links.self.href")
                .value(endsWith("/api/regiones/2")));

        verify(regionService).crear(any(Region.class));
    }

    @Test
    void debeRechazarNombreVacio() throws Exception {
        mockMvc.perform(post("/api/regiones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": ""
                    }
                    """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(regionService);
    }

    @Test
    void debeDevolver404SiNoExiste() throws Exception {
        when(regionService.buscarPorId(999L))
            .thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Región no encontrada"
            ));

        mockMvc.perform(get("/api/regiones/999"))
            .andExpect(status().isNotFound());
    }
}