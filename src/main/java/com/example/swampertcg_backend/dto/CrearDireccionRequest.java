package com.example.swampertcg_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearDireccionRequest(
    @NotBlank String calle,
    @NotBlank String numero,
    String departamento,
    @NotNull Long comunaId
) {}
