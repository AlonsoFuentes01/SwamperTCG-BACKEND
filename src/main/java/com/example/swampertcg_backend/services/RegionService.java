package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.repository.RegionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegionService {

    private final RegionRepository regionRepository;

    public List<Region> listar() {
        return regionRepository.findAll();
    }

    public Region buscarPorId(Long id) {
        return regionRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Región no encontrada"
            ));
    }

    @Transactional
    public Region crear(Region datos) {
        Region region = new Region();
        region.setNombre(datos.getNombre().trim());
        return regionRepository.save(region);
    }

    @Transactional
    public Region actualizar(Long id, Region datos) {
        Region region = buscarPorId(id);
        region.setNombre(datos.getNombre().trim());
        return regionRepository.save(region);
    }

    @Transactional
    public void eliminar(Long id) {
        Region region = buscarPorId(id);
        regionRepository.delete(region);
    }
}
