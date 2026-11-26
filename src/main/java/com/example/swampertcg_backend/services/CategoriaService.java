package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Categoria;
import com.example.swampertcg_backend.repository.CategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Categoría no encontrada"
            ));
    }

    @Transactional
    public Categoria crear(Categoria datos) {
        String nombreLimpio = datos.getNombre().trim();
        validarNombreUnico(nombreLimpio, null);

        Categoria categoria = new Categoria();
        categoria.setNombre(nombreLimpio);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long id, Categoria datos) {
        Categoria categoria = buscarPorId(id);
        String nombreLimpio = datos.getNombre().trim();
        validarNombreUnico(nombreLimpio, id);

        categoria.setNombre(nombreLimpio);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarPorId(id);
        categoriaRepository.delete(categoria);
    }

    private void validarNombreUnico(String nombre, Long idActual) {
        boolean existe = categoriaRepository.findAll().stream()
            .anyMatch(c ->
                c.getNombre().equalsIgnoreCase(nombre)
                && (idActual == null || !c.getId().equals(idActual))
            );
        if (existe) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una categoría con ese nombre"
            );
        }
    }
}
