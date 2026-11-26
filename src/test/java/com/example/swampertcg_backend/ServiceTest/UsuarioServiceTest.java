package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.repository.RolRepository;
import com.example.swampertcg_backend.repository.UsuarioRepository;
import com.example.swampertcg_backend.services.UsuarioService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void crear_correoValido_normalizaCorreoYGuarda() {
        Rol rol = new Rol();
        rol.setId(2L);
        rol.setNombre("CLIENTE");

        Usuario datos = new Usuario();
        datos.setNombre("Fabri");
        datos.setCorreo("  Fabri@SwamperTCG.cl ");
        datos.setPasswordHash("secret123");
        datos.setRol(rol);

        when(usuarioRepository.existsByCorreo("fabri@swampertcg.cl")).thenReturn(false);
        when(rolRepository.findById(2L)).thenReturn(Optional.of(rol));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario creado = usuarioService.crear(datos);

        assertEquals("fabri@swampertcg.cl", creado.getCorreo());
        assertEquals("Fabri", creado.getNombre());
    }

    @Test
    void crear_correoDuplicado_lanzaConflict() {
        Usuario datos = new Usuario();
        datos.setNombre("Fabri");
        datos.setCorreo("fabri@swampertcg.cl");
        datos.setPasswordHash("secret123");

        when(usuarioRepository.existsByCorreo("fabri@swampertcg.cl")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> usuarioService.crear(datos)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
