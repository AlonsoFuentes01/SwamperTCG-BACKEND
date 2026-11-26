package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.Imagen;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImagenRepository extends JpaRepository<Imagen, Long> {

    List<Imagen> findByProducto_IdOrderByOrdenAscIdAsc(Long productoId);
}