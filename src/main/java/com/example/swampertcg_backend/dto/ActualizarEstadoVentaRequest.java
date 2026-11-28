package com.example.swampertcg_backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ActualizarEstadoVentaRequest(@NotBlank String estado) {}
