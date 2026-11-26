package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.model.Direccion;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.repository.ComunaRepository;
import com.example.swampertcg_backend.repository.DireccionRepository;
import com.example.swampertcg_backend.repository.UsuarioRepository;
import com.example.swampertcg_backend.services.DireccionService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class DireccionServiceTest {

    @Mock
    private DireccionRepository direccionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ComunaRepository comunaRepository;

    @InjectMocks
    private DireccionService direccionService;

    @Test
    void crear_datosValidos_guardaDireccion() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Comuna comuna = new Comuna();
        comuna.setId(5L);

        Direccion datos = new Direccion();
        datos.setCalle("Av. Pajaritos");
        datos.setNumero("1234");
        datos.setDepartamento("   ");
        datos.setUsuario(usuario);
        datos.setComuna(comuna);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(comunaRepository.findById(5L)).thenReturn(Optional.of(comuna));
        when(direccionRepository.save(any(Direccion.class))).thenAnswer(inv -> inv.getArgument(0));

        Direccion creada = direccionService.crear(datos);

        assertEquals("Av. Pajaritos", creada.getCalle());
        assertNull(creada.getDepartamento());
    }

    @Test
    void listarPorUsuario_usuarioNoExiste_lanzaNotFound() {
        when(usuarioRepository.existsById(77L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> direccionService.listarPorUsuario(77L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
