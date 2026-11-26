package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.ProductoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoCategoriaRepository
        extends JpaRepository<ProductoCategoria, Long> {

    List<ProductoCategoria> findByProducto_Id(Long productoId);

    List<ProductoCategoria> findByCategoria_Id(Long categoriaId);

    boolean existsByProducto_IdAndCategoria_Id(
        Long productoId,
        Long categoriaId
    );
}