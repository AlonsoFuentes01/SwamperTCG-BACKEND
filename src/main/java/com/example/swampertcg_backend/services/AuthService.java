package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.dto.LoginRequest;
import com.example.swampertcg_backend.dto.RegisterRequest;
import com.example.swampertcg_backend.dto.AuthResponse;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.repository.UsuarioRepository;
import com.example.swampertcg_backend.repository.RolRepository;
import com.example.swampertcg_backend.security.JwtService;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        if (request.correo() == null ||
            request.password() == null ||
            request.correo().isBlank() ||
            request.password().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Correo y password son obligatorios"
            );
        }

        String correo = request.correo()
            .trim()
            .toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository
            .findByCorreo(correo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
            ));

        System.out.println("DEBUG Usuario encontrado: " + usuario.getId());

        System.out.println("DEBUG Hash compatible: " +
            passwordEncoder.matches(
                request.password(),
                usuario.getPasswordHash()
            ));

        System.out.println("DEBUG Rol: " +
            usuario.getRol().getNombre());

        if (!passwordEncoder.matches(
                request.password(),
                usuario.getPasswordHash())) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
            );
        }

        return generarRespuesta(usuario);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (request.nombre() == null ||
            request.nombre().isBlank() ||
            request.correo() == null ||
            request.correo().isBlank() ||
            request.password() == null ||
            request.password().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Todos los campos son obligatorios"
            );
        }

        String correo = request.correo()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo ya está registrado"
            );
        }

        if (request.password().length() < 8 ||
            request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La contraseña debe tener al menos 8 caracteres y no superar 72 bytes"
            );
        }

        Rol rolCliente = rolRepository.findAll()
            .stream()
            .filter(rol -> "CLIENTE".equals(rol.getNombre()))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "El rol CLIENTE no está configurado"
            ));

        Usuario usuario = new Usuario();

        usuario.setNombre(request.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setPasswordHash(
            passwordEncoder.encode(request.password())
        );
        usuario.setRol(rolCliente);

        Usuario usuarioGuardado =
            usuarioRepository.save(usuario);

        return generarRespuesta(usuarioGuardado);
    }

    private AuthResponse generarRespuesta(Usuario usuario) {

        String rol = usuario.getRol().getNombre();

        String token = jwtService.generateToken(
            usuario.getCorreo(),
            rol
        );

        return new AuthResponse(
            token,
            "Bearer",
            usuario.getCorreo(),
            rol
        );
    }
}