package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Imagen;
import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.repository.ImagenRepository;
import com.example.swampertcg_backend.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ImagenService {

    private final ImagenRepository imagenRepository;
    private final ProductoRepository productoRepository;

    public List<Imagen> listar() {
        return imagenRepository.findAll();
    }

    public List<Imagen> listarPorProducto(Long productoId) {
        if (!productoRepository.existsById(productoId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
            );
        }
        return imagenRepository.findByProducto_IdOrderByOrdenAscIdAsc(productoId);
    }

    public Imagen buscarPorId(Long id) {
        return imagenRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Imagen no encontrada"
            ));
    }

    @Transactional
    public Imagen crear(Imagen datos) {
        Producto producto = resolverProducto(datos);

        Imagen imagen = new Imagen();
        imagen.setUrl(datos.getUrl().trim());
        imagen.setOrden(datos.getOrden() != null ? datos.getOrden() : 0);
        imagen.setProducto(producto);

        return imagenRepository.save(imagen);
    }

    @Transactional
    public Imagen actualizar(Long id, Imagen datos) {
        Imagen imagen = buscarPorId(id);

        imagen.setUrl(datos.getUrl().trim());
        if (datos.getOrden() != null) {
            imagen.setOrden(datos.getOrden());
        }
        if (datos.getProducto() != null && datos.getProducto().getId() != null) {
            imagen.setProducto(resolverProducto(datos));
        }

        return imagenRepository.save(imagen);
    }

    @Transactional
    public void eliminar(Long id) {
        Imagen imagen = buscarPorId(id);
        imagenRepository.delete(imagen);
    }

    private Producto resolverProducto(Imagen datos) {
        if (datos.getProducto() == null || datos.getProducto().getId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar un producto válido"
            );
        }
        return productoRepository.findById(datos.getProducto().getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
            ));
    }
}
