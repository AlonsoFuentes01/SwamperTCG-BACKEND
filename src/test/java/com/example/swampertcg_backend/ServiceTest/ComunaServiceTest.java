package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.repository.ComunaRepository;
import com.example.swampertcg_backend.repository.RegionRepository;
import com.example.swampertcg_backend.services.ComunaService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ComunaServiceTest {

    @Mock
    private ComunaRepository comunaRepository;

    @Mock
    private RegionRepository regionRepository;

    @InjectMocks
    private ComunaService comunaService;

    @Test
    void listarPorRegion_regionExiste_retornaComunas() {
        Comuna maipu = new Comuna();
        maipu.setId(1L);
        maipu.setNombre("Maipú");

        when(regionRepository.existsById(13L)).thenReturn(true);
        when(comunaRepository.findByRegion_Id(13L)).thenReturn(List.of(maipu));

        List<Comuna> resultado = comunaService.listarPorRegion(13L);

        assertEquals(1, resultado.size());
        assertEquals("Maipú", resultado.get(0).getNombre());
    }

    @Test
    void crear_sinRegion_lanzaBadRequest() {
        Comuna datos = new Comuna();
        datos.setNombre("Maipú");

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> comunaService.crear(datos)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void crear_regionValida_guardaComuna() {
        Region region = new Region();
        region.setId(13L);
        region.setNombre("Metropolitana");

        Comuna datos = new Comuna();
        datos.setNombre("Maipú");
        datos.setRegion(region);

        when(regionRepository.findById(13L)).thenReturn(Optional.of(region));
        when(comunaRepository.save(any(Comuna.class))).thenAnswer(inv -> inv.getArgument(0));

        Comuna creada = comunaService.crear(datos);

        assertEquals("Maipú", creada.getNombre());
        assertEquals(13L, creada.getRegion().getId());
    }
}
