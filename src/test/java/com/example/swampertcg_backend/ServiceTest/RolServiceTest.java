package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.repository.RolRepository;
import com.example.swampertcg_backend.services.RolService;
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
class RolServiceTest {

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private RolService rolService;

    @Test
    void listar_retornaTodosLosRoles() {
        Rol admin = new Rol();
        admin.setId(1L);
        admin.setNombre("ADMIN");

        when(rolRepository.findAll()).thenReturn(List.of(admin));

        List<Rol> resultado = rolService.listar();

        assertEquals(1, resultado.size());
        assertEquals("ADMIN", resultado.get(0).getNombre());
    }

    @Test
    void crear_guardaYRetornaRol() {
        Rol entrada = new Rol();
        entrada.setNombre("CLIENTE");

        when(rolRepository.save(any(Rol.class))).thenAnswer(inv -> {
            Rol r = inv.getArgument(0);
            r.setId(2L);
            return r;
        });

        Rol creado = rolService.crear(entrada);

        assertEquals(2L, creado.getId());
        assertEquals("CLIENTE", creado.getNombre());
    }

    @Test
    void buscarPorId_noExiste_lanzaNotFound() {
        when(rolRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> rolService.buscarPorId(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
