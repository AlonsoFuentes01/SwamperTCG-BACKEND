package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.repository.RegionRepository;
import com.example.swampertcg_backend.services.RegionService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RegionServiceTest {

    @Mock
    private RegionRepository regionRepository;

    @InjectMocks
    private RegionService regionService;

    @Test
    void crear_recortaEspaciosYGuarda() {
        Region datos = new Region();
        datos.setNombre("  Metropolitana  ");

        when(regionRepository.save(any(Region.class))).thenAnswer(inv -> inv.getArgument(0));

        Region creada = regionService.crear(datos);

        assertEquals("Metropolitana", creada.getNombre());
    }

    @Test
    void buscarPorId_noExiste_lanzaNotFound() {
        when(regionRepository.findById(10L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> regionService.buscarPorId(10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
