package com.example.swampertcg_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record CrearVentaRequest(
    @NotNull Long metodoPagoId,
    @NotNull Long metodoEnvioId,
    Long direccionId,
    @NotEmpty List<@Valid ItemCompra> items
) {
    public record ItemCompra(
        @NotNull Long productoId,
        @NotNull @Positive Integer cantidad
    ) {}
}
