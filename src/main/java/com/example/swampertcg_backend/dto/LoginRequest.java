package com.example.swampertcg_backend.dto;

public record LoginRequest(
    String correo,
    String password
) {
}