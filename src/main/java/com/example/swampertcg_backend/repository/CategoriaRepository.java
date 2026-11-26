package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}