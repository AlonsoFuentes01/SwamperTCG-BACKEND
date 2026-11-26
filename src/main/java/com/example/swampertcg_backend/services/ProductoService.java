package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.repository.ProductoRepository;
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
public class ProductoService {

    private final ProductoRepository productoRepository;

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
            ));
    }

    public List<Producto> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return listar();
        }
        return productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
    }

    public List<Producto> listarDestacados() {
        return productoRepository.findByDestacadaTrue();
    }

    @Transactional
    public Producto crear(Producto datos) {
        validarPrecioYStock(datos.getPrecio(), datos.getStock());

        Producto producto = new Producto();
        producto.setNombre(datos.getNombre().trim());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setIdioma(datos.getIdioma().trim());
        producto.setEstado(datos.getEstado().trim());
        producto.setDestacada(
            datos.getDestacada() != null ? datos.getDestacada() : Boolean.FALSE
        );

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        Producto producto = buscarPorId(id);
        validarPrecioYStock(datos.getPrecio(), datos.getStock());

        producto.setNombre(datos.getNombre().trim());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setIdioma(datos.getIdioma().trim());
        producto.setEstado(datos.getEstado().trim());
        if (datos.getDestacada() != null) {
            producto.setDestacada(datos.getDestacada());
        }

        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        productoRepository.delete(producto);
    }

    private void validarPrecioYStock(BigDecimal precio, Integer stock) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El precio debe ser mayor o igual a 0"
            );
        }
        if (stock == null || stock < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El stock debe ser mayor o igual a 0"
            );
        }
    }
}
