package com.example.swampertcg_backend.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.List;
public final class MazoDto {
 private MazoDto() {}
 public record Datos(@NotBlank @Size(max=255) String nombre,@Size(max=1000) String descripcion) {}
 public record Agregar(@NotNull @Positive Long productoId,@NotNull @Positive Integer cantidad) {}
 public record Cantidad(@NotNull @Positive Integer cantidad) {}
 public record Carta(Long productoId,String nombre,String imagen,BigDecimal precio,int cantidad) {}
 public record Detalle(Long id,String nombre,String descripcion,Instant fechaCreacion,List<Carta> cartas) {}
}
