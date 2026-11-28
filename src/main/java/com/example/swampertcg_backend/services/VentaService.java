package com.example.swampertcg_backend.services;

import com.example.swampertcg_backend.dto.CrearVentaRequest;
import com.example.swampertcg_backend.model.DetalleVenta;
import com.example.swampertcg_backend.model.Direccion;
import com.example.swampertcg_backend.model.MetodoEnvio;
import com.example.swampertcg_backend.model.MetodoPago;
import com.example.swampertcg_backend.model.Producto;
import com.example.swampertcg_backend.model.Usuario;
import com.example.swampertcg_backend.model.Venta;
import com.example.swampertcg_backend.repository.DetalleVentaRepository;
import com.example.swampertcg_backend.repository.DireccionRepository;
import com.example.swampertcg_backend.repository.MetodoEnvioRepository;
import com.example.swampertcg_backend.repository.MetodoPagoRepository;
import com.example.swampertcg_backend.repository.ProductoRepository;
import com.example.swampertcg_backend.repository.UsuarioRepository;
import com.example.swampertcg_backend.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Comparator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaService {

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
        "PENDIENTE",
        "PAGADA",
        "ENVIADA",
        "ENTREGADA",
        "CANCELADA"
    );

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final MetodoEnvioRepository metodoEnvioRepository;
    private final DireccionRepository direccionRepository;
    private final ProductoRepository productoRepository;

    public List<Venta> listar() {
        return ventaRepository.findAll();
    }

    public Venta buscarPorId(Long id) {
        return ventaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Venta no encontrada"
            ));
    }

    public Venta buscarPorIdDeUsuario(Long id, String correo) {
        Venta venta = buscarPorId(id);
        if (correo == null || !venta.getUsuario().getCorreo().equalsIgnoreCase(correo.trim())) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Venta no encontrada"
            );
        }
        return venta;
    }

    public List<Venta> listarPorCorreoUsuario(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "No se pudo identificar al usuario autenticado"
            );
        }
        Usuario usuario = usuarioRepository.findByCorreo(correo.trim().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));
        return ventaRepository.findByUsuario_IdOrderByFechaDesc(usuario.getId());
    }

    public List<Venta> listarPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            );
        }
        return ventaRepository.findByUsuario_IdOrderByFechaDesc(usuarioId);
    }

    @Transactional
    public Venta crearVenta(String correoUsuario, CrearVentaRequest request) {
        if (request == null
                || correoUsuario == null
                || correoUsuario.isBlank()
                || request.metodoPagoId() == null
                || request.metodoEnvioId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar método de pago y método de envío"
            );
        }

        if (request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La venta debe incluir al menos un producto"
            );
        }

        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario.trim().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));

        MetodoPago metodoPago = metodoPagoRepository.findById(request.metodoPagoId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Método de pago no encontrado"
            ));

        MetodoEnvio metodoEnvio = metodoEnvioRepository.findById(request.metodoEnvioId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Método de envío no encontrado"
            ));

        String direccionEnvioSnapshot = null;
        BigDecimal costoEnvioAplicado = BigDecimal.ZERO;

        if (Boolean.TRUE.equals(metodoEnvio.getRequiereDireccion())) {
            if (request.direccionId() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El método de envío seleccionado requiere una dirección"
                );
            }

            Direccion direccion = direccionRepository.findById(request.direccionId())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Dirección no encontrada"
                ));

            if (!direccion.getUsuario().getId().equals(usuario.getId())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La dirección seleccionada no pertenece al usuario"
                );
            }

            direccionEnvioSnapshot = formatearDireccion(direccion);
            costoEnvioAplicado = metodoEnvio.getCosto() != null
                ? metodoEnvio.getCosto()
                : BigDecimal.ZERO;
        }

        Map<Long, Integer> cantidadesPorProducto = new TreeMap<>();
        for (CrearVentaRequest.ItemCompra item : request.items()) {
            if (item == null || item.productoId() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cada ítem debe indicar un producto válido"
                );
            }
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad de cada producto debe ser mayor a 0"
                );
            }
            cantidadesPorProducto.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        Venta venta = new Venta();
        venta.setFecha(Instant.now());
        venta.setEstado("PENDIENTE");
        venta.setDireccionEnvio(direccionEnvioSnapshot);
        venta.setCostoEnvio(costoEnvioAplicado);
        venta.setUsuario(usuario);
        venta.setMetodoPago(metodoPago);
        venta.setMetodoEnvio(metodoEnvio);

        BigDecimal subtotalProductos = BigDecimal.ZERO;
        List<DetalleVenta> detalles = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : cantidadesPorProducto.entrySet()) {
            Long productoId = entry.getKey();
            Integer cantidad = entry.getValue();

            Producto producto = productoRepository.findByIdForUpdate(productoId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado (ID: " + productoId + ")"
                ));

            if (producto.getStock() < cantidad) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuficiente para el producto: " + producto.getNombre()
                );
            }

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            BigDecimal precioUnitario = producto.getPrecio();
            BigDecimal subtotalLinea = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
            subtotalProductos = subtotalProductos.add(subtotalLinea);

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalles.add(detalle);
        }

        venta.setTotal(subtotalProductos.add(costoEnvioAplicado));

        Venta ventaGuardada = ventaRepository.save(venta);
        detalleVentaRepository.saveAll(detalles);

        return ventaGuardada;
    }

    @Transactional
    public Venta actualizarEstado(Long id, String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar un estado válido"
            );
        }

        String estadoNormalizado = nuevoEstado.trim().toUpperCase(Locale.ROOT);
        if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Estado de venta no válido: " + nuevoEstado
            );
        }

        Venta venta = ventaRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Venta no encontrada"
            ));
        String estadoAnterior = venta.getEstado();

        if (estadoAnterior.equals(estadoNormalizado)) {
            return venta;
        }

        boolean transicionPermitida = switch (estadoAnterior) {
            case "PENDIENTE" -> Set.of("PAGADA", "CANCELADA").contains(estadoNormalizado);
            case "PAGADA" -> "ENVIADA".equals(estadoNormalizado);
            case "ENVIADA" -> "ENTREGADA".equals(estadoNormalizado);
            default -> false;
        };

        if (!transicionPermitida) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se permite cambiar la venta de " + estadoAnterior + " a " + estadoNormalizado
            );
        }

        if ("CANCELADA".equals(estadoNormalizado)) {
            List<DetalleVenta> detalles = detalleVentaRepository.findByVenta_Id(venta.getId())
                .stream()
                .sorted(Comparator.comparing(detalle -> detalle.getProducto().getId()))
                .toList();
            for (DetalleVenta detalle : detalles) {
                Producto producto = productoRepository.findByIdForUpdate(detalle.getProducto().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto asociado a la venta no encontrado"
                    ));
                producto.setStock(producto.getStock() + detalle.getCantidad());
                productoRepository.save(producto);
            }
        }

        venta.setEstado(estadoNormalizado);
        return ventaRepository.save(venta);
    }

    private String formatearDireccion(Direccion direccion) {
        StringBuilder sb = new StringBuilder();
        sb.append(direccion.getCalle()).append(" ").append(direccion.getNumero());

        if (direccion.getDepartamento() != null && !direccion.getDepartamento().isBlank()) {
            sb.append(", Depto. ").append(direccion.getDepartamento());
        }

        sb.append(", ").append(direccion.getComuna().getNombre());
        sb.append(", ").append(direccion.getComuna().getRegion().getNombre());
        return sb.toString();
    }
}
