package com.example.swampertcg_backend.ServiceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import com.example.swampertcg_backend.model.*;
import com.example.swampertcg_backend.repository.*;
import com.example.swampertcg_backend.services.VentaService;
import com.example.swampertcg_backend.dto.CrearVentaRequest;
import com.example.swampertcg_backend.dto.CrearVentaRequest.ItemCompra;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock private VentaRepository ventaRepository;
    @Mock private DetalleVentaRepository detalleVentaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private MetodoPagoRepository metodoPagoRepository;
    @Mock private MetodoEnvioRepository metodoEnvioRepository;
    @Mock private DireccionRepository direccionRepository;
    @Mock private ProductoRepository productoRepository;

    @InjectMocks
    private VentaService ventaService;

    private static final String CORREO_CLIENTE =
        "cliente@swampertcg.cl";

    @Test
    void crearVenta_retiroEnTienda_calculaTotalYDescuentaStock() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo(CORREO_CLIENTE);

        MetodoPago pago = new MetodoPago();
        pago.setId(1L);
        pago.setNombre("Transferencia");

        MetodoEnvio retiro = new MetodoEnvio();
        retiro.setId(1L);
        retiro.setNombre("Retiro en tienda");
        retiro.setCosto(BigDecimal.ZERO);
        retiro.setRequiereDireccion(false);

        Producto carta = new Producto();
        carta.setId(10L);
        carta.setNombre("Swampert ex");
        carta.setPrecio(new BigDecimal("15000.00"));
        carta.setStock(5);

        when(usuarioRepository.findByCorreo(CORREO_CLIENTE))
            .thenReturn(Optional.of(usuario));

        when(metodoPagoRepository.findById(1L))
            .thenReturn(Optional.of(pago));

        when(metodoEnvioRepository.findById(1L))
            .thenReturn(Optional.of(retiro));

        when(productoRepository.findByIdForUpdate(10L))
            .thenReturn(Optional.of(carta));

        when(ventaRepository.save(any(Venta.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        CrearVentaRequest request = new CrearVentaRequest(
            1L,
            1L,
            null,
            List.of(new ItemCompra(10L, 2))
        );

        Venta resultado = ventaService.crearVenta(
            CORREO_CLIENTE,
            request
        );

        assertEquals(
            new BigDecimal("30000.00"),
            resultado.getTotal()
        );

        assertEquals(
            BigDecimal.ZERO,
            resultado.getCostoEnvio()
        );

        assertNull(resultado.getDireccionEnvio());
        assertEquals(3, carta.getStock());

        verify(detalleVentaRepository).saveAll(anyList());
    }

    @Test
    void crearVenta_despachoADomicilio_congelaDireccionYSumaCostoEnvio() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo(CORREO_CLIENTE);

        Region region = new Region();
        region.setNombre("Metropolitana");

        Comuna comuna = new Comuna();
        comuna.setNombre("Maipú");
        comuna.setRegion(region);

        Direccion direccion = new Direccion();
        direccion.setId(5L);
        direccion.setCalle("Av. Pajaritos");
        direccion.setNumero("1234");
        direccion.setUsuario(usuario);
        direccion.setComuna(comuna);

        MetodoPago pago = new MetodoPago();
        pago.setId(1L);

        MetodoEnvio despacho = new MetodoEnvio();
        despacho.setId(2L);
        despacho.setNombre("Despacho a domicilio");
        despacho.setCosto(new BigDecimal("3990.00"));
        despacho.setRequiereDireccion(true);

        Producto carta = new Producto();
        carta.setId(10L);
        carta.setNombre("Swampert ex");
        carta.setPrecio(new BigDecimal("15000.00"));
        carta.setStock(5);

        when(usuarioRepository.findByCorreo(CORREO_CLIENTE))
            .thenReturn(Optional.of(usuario));

        when(metodoPagoRepository.findById(1L))
            .thenReturn(Optional.of(pago));

        when(metodoEnvioRepository.findById(2L))
            .thenReturn(Optional.of(despacho));

        when(direccionRepository.findById(5L))
            .thenReturn(Optional.of(direccion));

        when(productoRepository.findByIdForUpdate(10L))
            .thenReturn(Optional.of(carta));

        when(ventaRepository.save(any(Venta.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        CrearVentaRequest request = new CrearVentaRequest(
            1L,
            2L,
            5L,
            List.of(new ItemCompra(10L, 1))
        );

        Venta resultado = ventaService.crearVenta(
            CORREO_CLIENTE,
            request
        );

        assertEquals(
            new BigDecimal("18990.00"),
            resultado.getTotal()
        );

        assertEquals(
            new BigDecimal("3990.00"),
            resultado.getCostoEnvio()
        );

        assertEquals(
            "Av. Pajaritos 1234, Maipú, Metropolitana",
            resultado.getDireccionEnvio()
        );

        assertEquals(4, carta.getStock());
    }

    @Test
    void crearVenta_stockInsuficiente_lanzaConflict() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo(CORREO_CLIENTE);

        MetodoPago pago = new MetodoPago();
        pago.setId(1L);

        MetodoEnvio retiro = new MetodoEnvio();
        retiro.setId(1L);
        retiro.setRequiereDireccion(false);

        Producto carta = new Producto();
        carta.setId(10L);
        carta.setNombre("Swampert ex");
        carta.setPrecio(new BigDecimal("15000.00"));
        carta.setStock(1);

        when(usuarioRepository.findByCorreo(CORREO_CLIENTE))
            .thenReturn(Optional.of(usuario));

        when(metodoPagoRepository.findById(1L))
            .thenReturn(Optional.of(pago));

        when(metodoEnvioRepository.findById(1L))
            .thenReturn(Optional.of(retiro));

        when(productoRepository.findByIdForUpdate(10L))
            .thenReturn(Optional.of(carta));

        CrearVentaRequest request = new CrearVentaRequest(
            1L,
            1L,
            null,
            List.of(new ItemCompra(10L, 4))
        );

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> ventaService.crearVenta(
                CORREO_CLIENTE,
                request
            )
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(1, carta.getStock());

        verify(ventaRepository, never()).save(any());
    }
}