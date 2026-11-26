package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.model.Categoria;
import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.model.ProductoCategoria;
import com.example.swampertcg_backend.repository.CategoriaRepository;
import com.example.swampertcg_backend.repository.ProductoCategoriaRepository;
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
public class ProductoCategoriaService {

    private final ProductoCategoriaRepository productoCategoriaRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<ProductoCategoria> listar() {
        return productoCategoriaRepository.findAll();
    }

    public ProductoCategoria buscarPorId(Long id) {
        return productoCategoriaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Relación producto-categoría no encontrada"
            ));
    }

    public List<ProductoCategoria> listarPorProducto(Long productoId) {
        if (!productoRepository.existsById(productoId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
            );
        }
        return productoCategoriaRepository.findByProducto_Id(productoId);
    }

    public List<ProductoCategoria> listarPorCategoria(Long categoriaId) {
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Categoría no encontrada"
            );
        }
        return productoCategoriaRepository.findByCategoria_Id(categoriaId);
    }

    @Transactional
    public ProductoCategoria asignar(Long productoId, Long categoriaId) {
        if (productoId == null || categoriaId == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar productoId y categoriaId"
            );
        }

        if (productoCategoriaRepository
                .existsByProducto_IdAndCategoria_Id(productoId, categoriaId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El producto ya tiene asignada esta categoría"
            );
        }

        Producto producto = productoRepository.findById(productoId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
            ));

        Categoria categoria = categoriaRepository.findById(categoriaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Categoría no encontrada"
            ));

        ProductoCategoria relacion = new ProductoCategoria();
        relacion.setProducto(producto);
        relacion.setCategoria(categoria);

        return productoCategoriaRepository.save(relacion);
    }

    @Transactional
    public void eliminar(Long id) {
        ProductoCategoria relacion = buscarPorId(id);
        productoCategoriaRepository.delete(relacion);
    }
}
