package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.dto.CrearDireccionRequest;
import com.example.swampertcg_backend.model.Comuna;
import com.example.swampertcg_backend.model.Direccion;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.repository.ComunaRepository;
import com.example.swampertcg_backend.repository.DireccionRepository;
import com.example.swampertcg_backend.repository.UsuarioRepository;
import java.util.List;
import java.util.Locale;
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

    public List<Direccion> listarPorCorreoUsuario(String correo) {
        Usuario usuario = buscarUsuarioPorCorreo(correo);
        return direccionRepository.findByUsuario_Id(usuario.getId());
    }

    public Direccion buscarPorId(Long id) {
        return direccionRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Dirección no encontrada"
            ));
    }

    public Direccion buscarPropia(Long id, String correo) {
        Direccion direccion = buscarPorId(id);
        Usuario usuario = buscarUsuarioPorCorreo(correo);
        if (!direccion.getUsuario().getId().equals(usuario.getId())) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Dirección no encontrada"
            );
        }
        return direccion;
    }

    @Transactional
    public Direccion crearParaUsuario(String correo, CrearDireccionRequest datos) {
        Usuario usuario = buscarUsuarioPorCorreo(correo);
        Comuna comuna = comunaRepository.findById(datos.comunaId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Comuna no encontrada"
            ));

        Direccion direccion = new Direccion();
        aplicarDatos(direccion, datos, comuna);
        direccion.setUsuario(usuario);
        return direccionRepository.save(direccion);
    }

    @Transactional
    public Direccion actualizarPropia(Long id, String correo, CrearDireccionRequest datos) {
        Direccion direccion = buscarPropia(id, correo);
        Comuna comuna = comunaRepository.findById(datos.comunaId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Comuna no encontrada"
            ));
        aplicarDatos(direccion, datos, comuna);
        return direccionRepository.save(direccion);
    }

    @Transactional
    public void eliminarPropia(Long id, String correo) {
        direccionRepository.delete(buscarPropia(id, correo));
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

    private Usuario buscarUsuarioPorCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "No se pudo identificar al usuario autenticado"
            );
        }
        return usuarioRepository.findByCorreo(correo.trim().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));
    }

    private void aplicarDatos(Direccion direccion, CrearDireccionRequest datos, Comuna comuna) {
        direccion.setCalle(datos.calle().trim());
        direccion.setNumero(datos.numero().trim());
        direccion.setDepartamento(limpiarDepartamento(datos.departamento()));
        direccion.setComuna(comuna);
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
