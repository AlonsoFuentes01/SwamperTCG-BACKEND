package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.model.Region;
import com.example.swampertcg_backend.repository.ComunaRepository;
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
public class ComunaService {

    private final ComunaRepository comunaRepository;
    private final RegionRepository regionRepository;

    public List<Comuna> listar() {
        return comunaRepository.findAll();
    }

    public List<Comuna> listarPorRegion(Long regionId) {
        if (!regionRepository.existsById(regionId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Región no encontrada"
            );
        }
        return comunaRepository.findByRegion_Id(regionId);
    }

    public Comuna buscarPorId(Long id) {
        return comunaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Comuna no encontrada"
            ));
    }

    @Transactional
    public Comuna crear(Comuna datos) {
        Region region = resolverRegion(datos);

        Comuna comuna = new Comuna();
        comuna.setNombre(datos.getNombre().trim());
        comuna.setRegion(region);
        return comunaRepository.save(comuna);
    }

    @Transactional
    public Comuna actualizar(Long id, Comuna datos) {
        Comuna comuna = buscarPorId(id);
        Region region = resolverRegion(datos);

        comuna.setNombre(datos.getNombre().trim());
        comuna.setRegion(region);
        return comunaRepository.save(comuna);
    }

    @Transactional
    public void eliminar(Long id) {
        Comuna comuna = buscarPorId(id);
        comunaRepository.delete(comuna);
    }

    private Region resolverRegion(Comuna datos) {
        if (datos.getRegion() == null || datos.getRegion().getId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar una región válida"
            );
        }
        return regionRepository.findById(datos.getRegion().getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Región no encontrada"
            ));
    }
}
