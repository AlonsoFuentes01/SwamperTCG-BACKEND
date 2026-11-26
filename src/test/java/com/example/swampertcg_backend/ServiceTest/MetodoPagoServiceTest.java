package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.MetodoPago;
import com.example.swampertcg_backend.repository.MetodoPagoRepository;
import com.example.swampertcg_backend.services.MetodoPagoService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MetodoPagoServiceTest {

    @Mock
    private MetodoPagoRepository metodoPagoRepository;

    @InjectMocks
    private MetodoPagoService metodoPagoService;

    @Test
    void crear_nombreValido_guardaMetodoPago() {
        MetodoPago datos = new MetodoPago();
        datos.setNombre("Webpay");

        when(metodoPagoRepository.findAll()).thenReturn(List.of());
        when(metodoPagoRepository.save(any(MetodoPago.class))).thenAnswer(inv -> inv.getArgument(0));

        MetodoPago creado = metodoPagoService.crear(datos);

        assertEquals("Webpay", creado.getNombre());
    }

    @Test
    void crear_nombreDuplicado_lanzaConflict() {
        MetodoPago existente = new MetodoPago();
        existente.setId(1L);
        existente.setNombre("Webpay");

        MetodoPago duplicado = new MetodoPago();
        duplicado.setNombre("WEBPAY");

        when(metodoPagoRepository.findAll()).thenReturn(List.of(existente));

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> metodoPagoService.crear(duplicado)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
