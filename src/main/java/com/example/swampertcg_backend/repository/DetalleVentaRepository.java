package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleVentaRepository
        extends JpaRepository<DetalleVenta, Long> {

    List<DetalleVenta> findByVenta_Id(Long ventaId);
}