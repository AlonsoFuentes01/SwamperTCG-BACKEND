package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Categoria;
import com.example.swampertcg_backend.repository.CategoriaRepository;
import com.example.swampertcg_backend.services.CategoriaService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void crear_nombreNuevo_guardaCategoria() {
        Categoria datos = new Categoria();
        datos.setNombre("Singles");

        when(categoriaRepository.findAll()).thenReturn(List.of());
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria creada = categoriaService.crear(datos);

        assertEquals("Singles", creada.getNombre());
    }

    @Test
    void crear_nombreDuplicado_lanzaConflict() {
        Categoria existente = new Categoria();
        existente.setId(1L);
        existente.setNombre("Singles");

        Categoria nueva = new Categoria();
        nueva.setNombre("singles");

        when(categoriaRepository.findAll()).thenReturn(List.of(existente));

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> categoriaService.crear(nueva)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
