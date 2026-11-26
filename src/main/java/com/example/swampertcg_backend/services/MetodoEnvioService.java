package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.MetodoEnvio;
import com.example.swampertcg_backend.repository.MetodoEnvioRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetodoEnvioService {

    private final MetodoEnvioRepository metodoEnvioRepository;

    public List<MetodoEnvio> listar() {
        return metodoEnvioRepository.findAll();
    }

    public MetodoEnvio buscarPorId(Long id) {
        return metodoEnvioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Método de envío no encontrado"
            ));
    }

    @Transactional
    public MetodoEnvio crear(MetodoEnvio datos) {
        String nombreLimpio = datos.getNombre().trim();
        validarNombreUnico(nombreLimpio, null);
        BigDecimal costoValidado = validarReglasEnvio(datos);

        MetodoEnvio metodoEnvio = new MetodoEnvio();
        metodoEnvio.setNombre(nombreLimpio);
        metodoEnvio.setRequiereDireccion(datos.getRequiereDireccion());
        metodoEnvio.setCosto(costoValidado);
        return metodoEnvioRepository.save(metodoEnvio);
    }

    @Transactional
    public MetodoEnvio actualizar(Long id, MetodoEnvio datos) {
        MetodoEnvio metodoEnvio = buscarPorId(id);
        String nombreLimpio = datos.getNombre().trim();
        validarNombreUnico(nombreLimpio, id);
        BigDecimal costoValidado = validarReglasEnvio(datos);

        metodoEnvio.setNombre(nombreLimpio);
        metodoEnvio.setRequiereDireccion(datos.getRequiereDireccion());
        metodoEnvio.setCosto(costoValidado);
        return metodoEnvioRepository.save(metodoEnvio);
    }

    @Transactional
    public void eliminar(Long id) {
        MetodoEnvio metodoEnvio = buscarPorId(id);
        metodoEnvioRepository.delete(metodoEnvio);
    }

    private BigDecimal validarReglasEnvio(MetodoEnvio datos) {
        if (datos.getRequiereDireccion() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar si el método de envío requiere dirección"
            );
        }

        if (!datos.getRequiereDireccion()) {
            if (datos.getCosto() != null
                    && datos.getCosto().compareTo(BigDecimal.ZERO) != 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Un método sin dirección (retiro en tienda) debe tener costo 0"
                );
            }
            return BigDecimal.ZERO;
        }

        if (datos.getCosto() == null
                || datos.getCosto().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El costo de despacho debe ser mayor o igual a 0"
            );
        }

        return datos.getCosto();
    }

    private void validarNombreUnico(String nombre, Long idActual) {
        boolean existe = metodoEnvioRepository.findAll().stream()
            .anyMatch(m ->
                m.getNombre().equalsIgnoreCase(nombre)
                && (idActual == null || !m.getId().equals(idActual))
            );
        if (existe) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un método de envío con ese nombre"
            );
        }
    }
}
