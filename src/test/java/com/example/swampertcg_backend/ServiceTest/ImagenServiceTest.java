package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Imagen;
import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.repository.ImagenRepository;
import com.example.swampertcg_backend.repository.ProductoRepository;
import com.example.swampertcg_backend.services.ImagenService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ImagenServiceTest {

    @Mock
    private ImagenRepository imagenRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ImagenService imagenService;

    @Test
    void crear_sinOrden_asignaOrdenCero() {
        Producto producto = new Producto();
        producto.setId(3L);

        Imagen datos = new Imagen();
        datos.setUrl("https://cdn.swampertcg.cl/swampert.png");
        datos.setOrden(null);
        datos.setProducto(producto);

        when(productoRepository.findById(3L)).thenReturn(Optional.of(producto));
        when(imagenRepository.save(any(Imagen.class))).thenAnswer(inv -> inv.getArgument(0));

        Imagen creada = imagenService.crear(datos);

        assertEquals(0, creada.getOrden());
        assertEquals("https://cdn.swampertcg.cl/swampert.png", creada.getUrl());
    }

    @Test
    void listarPorProducto_productoNoExiste_lanzaNotFound() {
        when(productoRepository.existsById(55L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> imagenService.listarPorProducto(55L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(imagenRepository, never()).findByProducto_IdOrderByOrdenAscIdAsc(any());
    }
}
