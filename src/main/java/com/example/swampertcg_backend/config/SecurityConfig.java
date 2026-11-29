package com.example.swampertcg_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/productos",
                    "/api/productos/**",
                    "/api/categorias",
                    "/api/categorias/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/imagenes",
                    "/api/imagenes/**",
                    "/api/metodos-pago",
                    "/api/metodos-pago/**",
                    "/api/metodos-envio",
                    "/api/metodos-envio/**",
                    "/api/regiones",
                    "/api/regiones/**",
                    "/api/comunas",
                    "/api/comunas/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/direcciones/mias",
                    "/api/direcciones/mias/**",
                    "/api/ventas/mias",
                    "/api/ventas/mias/**"
                ).hasAnyRole("ADMIN", "CLIENTE")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/direcciones/mias"
                ).hasAnyRole("ADMIN", "CLIENTE")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/direcciones/mias/**"
                ).hasAnyRole("ADMIN", "CLIENTE")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/direcciones/mias/**"
                ).hasAnyRole("ADMIN", "CLIENTE")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/ventas"
                ).hasAnyRole("ADMIN", "CLIENTE")

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login",
                    "/api/auth/register"
                ).permitAll()

                .requestMatchers("/api/mazos/mias", "/api/mazos/mias/**").hasAnyRole("ADMIN", "CLIENTE")

                .anyRequest().hasRole("ADMIN")
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt -> jwt
                    .jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter converter =
                new JwtGrantedAuthoritiesConverter();

        converter.setAuthoritiesClaimName("roles");
        converter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtConverter =
                new JwtAuthenticationConverter();

        jwtConverter.setJwtGrantedAuthoritiesConverter(converter);

        return jwtConverter;
    }
}
