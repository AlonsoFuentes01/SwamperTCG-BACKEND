package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DireccionRepository extends JpaRepository<Direccion, Long> {

    List<Direccion> findByUsuario_Id(Long usuarioId);
}