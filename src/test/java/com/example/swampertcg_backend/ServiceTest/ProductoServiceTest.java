package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.repository.ProductoRepository;
import com.example.swampertcg_backend.services.ProductoService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void crear_datosValidos_guardaProducto() {
        Producto datos = new Producto();
        datos.setNombre("Mudkip Holo");
        datos.setPrecio(new BigDecimal("4990.00"));
        datos.setStock(8);
        datos.setIdioma("Español");
        datos.setEstado("Near Mint");
        datos.setDestacada(null);

        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto creado = productoService.crear(datos);

        assertEquals("Mudkip Holo", creado.getNombre());
        assertFalse(creado.getDestacada());
    }

    @Test
    void crear_stockNegativo_lanzaBadRequest() {
        Producto datos = new Producto();
        datos.setNombre("Mudkip Holo");
        datos.setPrecio(new BigDecimal("4990.00"));
        datos.setStock(-1);
        datos.setIdioma("Español");
        datos.setEstado("Near Mint");

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> productoService.crear(datos)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
