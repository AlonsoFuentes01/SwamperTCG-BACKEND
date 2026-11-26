package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.model.Direccion;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.repository.ComunaRepository;
import com.example.swampertcg_backend.repository.DireccionRepository;
import com.example.swampertcg_backend.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ComunaRepository comunaRepository;

    public List<Direccion> listar() {
        return direccionRepository.findAll();
    }

    public List<Direccion> listarPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            );
        }
        return direccionRepository.findByUsuario_Id(usuarioId);
    }

    public Direccion buscarPorId(Long id) {
        return direccionRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Dirección no encontrada"
            ));
    }

    @Transactional
    public Direccion crear(Direccion datos) {
        Usuario usuario = resolverUsuario(datos);
        Comuna comuna = resolverComuna(datos);

        Direccion direccion = new Direccion();
        direccion.setCalle(datos.getCalle().trim());
        direccion.setNumero(datos.getNumero().trim());
        direccion.setDepartamento(limpiarDepartamento(datos.getDepartamento()));
        direccion.setUsuario(usuario);
        direccion.setComuna(comuna);

        return direccionRepository.save(direccion);
    }

    @Transactional
    public Direccion actualizar(Long id, Direccion datos) {
        Direccion direccion = buscarPorId(id);
        Comuna comuna = resolverComuna(datos);

        direccion.setCalle(datos.getCalle().trim());
        direccion.setNumero(datos.getNumero().trim());
        direccion.setDepartamento(limpiarDepartamento(datos.getDepartamento()));
        direccion.setComuna(comuna);

        return direccionRepository.save(direccion);
    }

    @Transactional
    public void eliminar(Long id) {
        Direccion direccion = buscarPorId(id);
        direccionRepository.delete(direccion);
    }

    private Usuario resolverUsuario(Direccion datos) {
        if (datos.getUsuario() == null || datos.getUsuario().getId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar un usuario válido"
            );
        }
        return usuarioRepository.findById(datos.getUsuario().getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));
    }

    private Comuna resolverComuna(Direccion datos) {
        if (datos.getComuna() == null || datos.getComuna().getId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar una comuna válida"
            );
        }
        return comunaRepository.findById(datos.getComuna().getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Comuna no encontrada"
            ));
    }

    private String limpiarDepartamento(String departamento) {
        if (departamento == null || departamento.isBlank()) {
            return null;
        }
        return departamento.trim();
    }
}
