package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.DetalleVenta;
import com.example.swampertcg_backend.repository.DetalleVentaRepository;
import com.example.swampertcg_backend.repository.VentaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DetalleVentaService {

    private final DetalleVentaRepository detalleVentaRepository;
    private final VentaRepository ventaRepository;

    public List<DetalleVenta> listar() {
        return detalleVentaRepository.findAll();
    }

    public DetalleVenta buscarPorId(Long id) {
        return detalleVentaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Detalle de venta no encontrado"
            ));
    }

    public List<DetalleVenta> listarPorVenta(Long ventaId) {
        if (!ventaRepository.existsById(ventaId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Venta no encontrada"
            );
        }
        return detalleVentaRepository.findByVenta_Id(ventaId);
    }
}
