package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.MetodoEnvio;
import com.example.swampertcg_backend.repository.MetodoEnvioRepository;
import com.example.swampertcg_backend.services.MetodoEnvioService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MetodoEnvioServiceTest {

    @Mock
    private MetodoEnvioRepository metodoEnvioRepository;

    @InjectMocks
    private MetodoEnvioService metodoEnvioService;

    @Test
    void crear_retiroSinDireccion_asignaCostoCero() {
        MetodoEnvio retiro = new MetodoEnvio();
        retiro.setNombre("Retiro en tienda");
        retiro.setRequiereDireccion(false);

        when(metodoEnvioRepository.findAll()).thenReturn(List.of());
        when(metodoEnvioRepository.save(any(MetodoEnvio.class))).thenAnswer(inv -> inv.getArgument(0));

        MetodoEnvio creado = metodoEnvioService.crear(retiro);

        assertEquals(BigDecimal.ZERO, creado.getCosto());
        assertFalse(creado.getRequiereDireccion());
    }

    @Test
    void crear_retiroConCostoDistintoDeCero_lanzaBadRequest() {
        MetodoEnvio retiro = new MetodoEnvio();
        retiro.setNombre("Retiro en tienda");
        retiro.setRequiereDireccion(false);
        retiro.setCosto(new BigDecimal("2500.00"));

        when(metodoEnvioRepository.findAll()).thenReturn(List.of());

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> metodoEnvioService.crear(retiro)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
