package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.MetodoPago;
import com.example.swampertcg_backend.repository.MetodoPagoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetodoPagoService {

    private final MetodoPagoRepository metodoPagoRepository;

    public List<MetodoPago> listar() {
        return metodoPagoRepository.findAll();
    }

    public MetodoPago buscarPorId(Long id) {
        return metodoPagoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Método de pago no encontrado"
            ));
    }

    @Transactional
    public MetodoPago crear(MetodoPago datos) {
        String nombreLimpio = datos.getNombre().trim();
        validarNombreUnico(nombreLimpio, null);

        MetodoPago metodoPago = new MetodoPago();
        metodoPago.setNombre(nombreLimpio);
        return metodoPagoRepository.save(metodoPago);
    }

    @Transactional
    public MetodoPago actualizar(Long id, MetodoPago datos) {
        MetodoPago metodoPago = buscarPorId(id);
        String nombreLimpio = datos.getNombre().trim();
        validarNombreUnico(nombreLimpio, id);

        metodoPago.setNombre(nombreLimpio);
        return metodoPagoRepository.save(metodoPago);
    }

    @Transactional
    public void eliminar(Long id) {
        MetodoPago metodoPago = buscarPorId(id);
        metodoPagoRepository.delete(metodoPago);
    }

    private void validarNombreUnico(String nombre, Long idActual) {
        boolean existe = metodoPagoRepository.findAll().stream()
            .anyMatch(m ->
                m.getNombre().equalsIgnoreCase(nombre)
                && (idActual == null || !m.getId().equals(idActual))
            );
        if (existe) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un método de pago con ese nombre"
            );
        }
    }
}
