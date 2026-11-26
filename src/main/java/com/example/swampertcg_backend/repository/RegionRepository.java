package com.example.swampertcg_backend.repository;

import com.example.swampertcg_backend.model.Region;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegionRepository extends JpaRepository<Region, Long> {
}