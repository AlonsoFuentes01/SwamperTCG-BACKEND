package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.dto.LoginRequest;
import com.example.swampertcg_backend.dto.RegisterRequest;
import com.example.swampertcg_backend.dto.AuthResponse;
import com.example.swampertcg_backend.services.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(
    name = "Autenticacion",
    description = "Inicio de sesion y registro con JWT"
)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener token JWT")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
            authService.login(request)
        );
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar un cliente y obtener token JWT")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(authService.register(request));
    }
}