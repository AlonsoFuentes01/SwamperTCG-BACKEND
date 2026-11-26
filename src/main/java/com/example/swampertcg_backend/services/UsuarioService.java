package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.repository.RolRepository;
import com.example.swampertcg_backend.repository.UsuarioRepository;

import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));
    }

    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(normalizarCorreo(correo))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));
    }

    @Transactional
    public Usuario crear(Usuario datos) {

        String correo = normalizarCorreo(datos.getCorreo());

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un usuario registrado con ese correo"
            );
        }

        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El nombre es obligatorio"
            );
        }

        validarPassword(datos.getPasswordHash());

        Rol rol = resolverRol(datos);

        Usuario usuario = new Usuario();

        usuario.setNombre(datos.getNombre().trim());
        usuario.setCorreo(correo);

        usuario.setPasswordHash(
            passwordEncoder.encode(datos.getPasswordHash())
        );

        usuario.setRol(rol);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizar(Long id, Usuario datos) {

        Usuario usuario = buscarPorId(id);

        if (datos.getNombre() != null && !datos.getNombre().isBlank()) {
            usuario.setNombre(datos.getNombre().trim());
        }

        if (datos.getCorreo() != null && !datos.getCorreo().isBlank()) {

            String nuevoCorreo = normalizarCorreo(datos.getCorreo());

            if (!nuevoCorreo.equals(usuario.getCorreo())
                    && usuarioRepository.existsByCorreo(nuevoCorreo)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario registrado con ese correo"
                );
            }

            usuario.setCorreo(nuevoCorreo);
        }

        if (datos.getPasswordHash() != null) {

            validarPassword(datos.getPasswordHash());

            usuario.setPasswordHash(
                passwordEncoder.encode(datos.getPasswordHash())
            );
        }

        if (datos.getRol() != null && datos.getRol().getId() != null) {
            usuario.setRol(resolverRol(datos));
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void eliminar(Long id) {

        Usuario usuario = buscarPorId(id);

        usuarioRepository.delete(usuario);
    }

    private Rol resolverRol(Usuario datos) {

        if (datos.getRol() == null || datos.getRol().getId() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar un rol válido"
            );
        }

        return rolRepository.findById(datos.getRol().getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Rol no encontrado"
            ));
    }

    private String normalizarCorreo(String correo) {

        if (correo == null || correo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El correo es obligatorio"
            );
        }

        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private void validarPassword(String password) {

        if (password == null || password.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La contraseña es obligatoria"
            );
        }

        if (password.length() < 8) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La contraseña debe tener al menos 8 caracteres"
            );
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La contraseña supera el máximo permitido por BCrypt"
            );
        }
    }
}