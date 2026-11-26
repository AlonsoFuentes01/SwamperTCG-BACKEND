package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findByUsuario_IdOrderByFechaDesc(Long usuarioId);
}
