package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.DetalleVenta;
import com.example.swampertcg_backend.repository.DetalleVentaRepository;
import com.example.swampertcg_backend.repository.VentaRepository;
import com.example.swampertcg_backend.services.DetalleVentaService;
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
class DetalleVentaServiceTest {

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private DetalleVentaService detalleVentaService;

    @Test
    void listarPorVenta_ventaExiste_retornaDetalles() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(new BigDecimal("10000.00"));

        when(ventaRepository.existsById(10L)).thenReturn(true);
        when(detalleVentaRepository.findByVenta_Id(10L)).thenReturn(List.of(detalle));

        List<DetalleVenta> resultado = detalleVentaService.listarPorVenta(10L);

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getCantidad());
    }

    @Test
    void listarPorVenta_ventaNoExiste_lanzaNotFound() {
        when(ventaRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> detalleVentaService.listarPorVenta(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
