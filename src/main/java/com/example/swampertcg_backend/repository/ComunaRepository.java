package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.Comuna;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComunaRepository extends JpaRepository<Comuna, Long> {

    List<Comuna> findByRegion_Id(Long regionId);
}