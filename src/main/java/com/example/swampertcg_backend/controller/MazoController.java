package com.example.swampertcg_backend.controller;

import com.example.swampertcg_backend.dto.MazoDto.*;
import com.example.swampertcg_backend.services.MazoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import java.util.List;
@RestController @RequestMapping("/api/mazos/mias") @RequiredArgsConstructor @Tag(name="Mazos")
public class MazoController {
 private final MazoService service;
 @GetMapping public List<Detalle> listar(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { return service.listar(jwt.getSubject()); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Detalle crear(@Valid @RequestBody Datos d,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { return service.crear(jwt.getSubject(),d); }
 @GetMapping("/{id}") public Detalle buscar(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { return service.buscar(jwt.getSubject(),id); }
 @PutMapping("/{id}") public Detalle editar(@PathVariable Long id,@Valid @RequestBody Datos d,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { return service.editar(jwt.getSubject(),id,d); }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { service.eliminar(jwt.getSubject(),id); }
 @PostMapping("/{id}/cartas") public Detalle agregar(@PathVariable Long id,@Valid @RequestBody Agregar d,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { return service.agregar(jwt.getSubject(),id,d); }
 @PatchMapping("/{id}/cartas/{productoId}") public Detalle cambiar(@PathVariable Long id,@PathVariable Long productoId,@Valid @RequestBody Cantidad d,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { return service.cambiar(jwt.getSubject(),id,productoId,d); }
 @DeleteMapping("/{id}/cartas/{productoId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void quitar(@PathVariable Long id,@PathVariable Long productoId,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) { service.quitar(jwt.getSubject(),id,productoId); }
}
