package com.example.swampertcg_backend.config;

import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.repository.UsuarioRepository;
import com.example.swampertcg_backend.repository.RolRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import java.util.Locale;

@Configuration
@ConditionalOnProperty(
    name = "admin.bootstrap.enabled",
    havingValue = "true"
)
public class AdminInitializer {

    @Bean
    CommandLineRunner crearAdmin(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.correo}") String correo,
            @Value("${admin.password}") String password) {

        return args -> {

            if (correo == null || correo.isBlank()) {
                throw new IllegalArgumentException(
                    "ADMIN_EMAIL debe tener un correo válido"
                );
            }

            String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);

            if (usuarioRepository.existsByCorreo(correoNormalizado)) {
                System.out.println("El usuario ya existe");
                return;
            }

            if (password.length() < 12) {
                throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 12 caracteres"
                );
            }

            Rol rolAdmin = rolRepository.findAll()
                .stream()
                .filter(rol -> "ADMIN".equals(rol.getNombre()))
                .findFirst()
                .orElseThrow(() ->
                    new IllegalStateException("No existe el rol ADMIN")
                );

            Usuario admin = new Usuario();

            admin.setNombre("Administrador");
            admin.setCorreo(correoNormalizado);
            admin.setPasswordHash(
                passwordEncoder.encode(password)
            );
            admin.setRol(rolAdmin);

            usuarioRepository.save(admin);

            System.out.println(
                "Administrador creado correctamente"
            );
        };
    }
}
