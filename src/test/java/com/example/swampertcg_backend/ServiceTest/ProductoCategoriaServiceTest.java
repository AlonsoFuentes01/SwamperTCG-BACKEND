package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Categoria;
import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.model.ProductoCategoria;
import com.example.swampertcg_backend.repository.CategoriaRepository;
import com.example.swampertcg_backend.repository.ProductoCategoriaRepository;
import com.example.swampertcg_backend.repository.ProductoRepository;
import com.example.swampertcg_backend.services.ProductoCategoriaService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProductoCategoriaServiceTest {

    @Mock
    private ProductoCategoriaRepository productoCategoriaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoCategoriaService productoCategoriaService;

    @Test
    void asignar_relacionNueva_guardaAsignacion() {
        Producto producto = new Producto();
        producto.setId(1L);

        Categoria categoria = new Categoria();
        categoria.setId(2L);

        when(productoCategoriaRepository.existsByProducto_IdAndCategoria_Id(1L, 2L))
            .thenReturn(false);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(productoCategoriaRepository.save(any(ProductoCategoria.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        ProductoCategoria asignada = productoCategoriaService.asignar(1L, 2L);

        assertEquals(1L, asignada.getProducto().getId());
        assertEquals(2L, asignada.getCategoria().getId());
    }

    @Test
    void asignar_relacionDuplicada_lanzaConflict() {
        when(productoCategoriaRepository.existsByProducto_IdAndCategoria_Id(1L, 2L))
            .thenReturn(true);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> productoCategoriaService.asignar(1L, 2L)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
