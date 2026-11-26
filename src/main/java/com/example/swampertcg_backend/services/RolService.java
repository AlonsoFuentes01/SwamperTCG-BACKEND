package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Rol;
import com.example.swampertcg_backend.repository.RolRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RolService {

    private final RolRepository rolRepository;

    public List<Rol> listar() {
        return rolRepository.findAll();
    }

    public Rol buscarPorId(Long id) {
        return rolRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Rol no encontrado"
            ));
    }

    @Transactional
    public Rol crear(Rol datos) {
        Rol rol = new Rol();
        rol.setNombre(datos.getNombre());

        return rolRepository.save(rol);
    }

    @Transactional
    public Rol actualizar(Long id, Rol datos) {
        Rol rol = buscarPorId(id);
        rol.setNombre(datos.getNombre());

        return rolRepository.save(rol);
    }

    @Transactional
    public void eliminar(Long id) {
        Rol rol = buscarPorId(id);
        rolRepository.delete(rol);
    }
}