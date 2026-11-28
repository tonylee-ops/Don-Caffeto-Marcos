package com.example.caffeto.service;

import com.example.caffeto.model.DetalleVenta;
import com.example.caffeto.model.EstadoPedido;
import com.example.caffeto.model.Producto;
import com.example.caffeto.model.Venta;
import com.example.caffeto.repository.ProductoRepository;
import com.example.caffeto.repository.UsuarioRepository;
import com.example.caffeto.repository.MesaRepository;
import com.example.caffeto.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MesaRepository mesaRepository;
    private final MesaService mesaService;

    public VentaService(VentaRepository ventaRepository, ProductoRepository productoRepository,
                        UsuarioRepository usuarioRepository, MesaRepository mesaRepository,
                        MesaService mesaService) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.mesaRepository = mesaRepository;
        this.mesaService = mesaService;
    }

    @Transactional(readOnly = true)
    public List<Venta> listar() {
        return ventaRepository.findAllConDetalles();
    }

    @Transactional(readOnly = true)
    public Venta buscar(Long id) {
        return ventaRepository.findByIdConDetalles(id)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada: " + id));
    }

    /**
     * Registra una venta a nombre del usuario que inició sesión. {@code cantidades} asocia el id del producto con la cantidad pedida.
     * Valida que haya stock suficiente, descuenta el stock y calcula el total.
     */
    public Venta registrar(String cliente, Map<Long, Integer> cantidades, String username, Long mesaId) {
        Venta venta = new Venta();
        com.example.caffeto.model.Mesa mesa = mesaId == null ? null : mesaRepository.findById(mesaId)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada: " + mesaId));
        venta.setMesa(mesa);
        if (cliente != null && !cliente.isBlank()) {
            venta.setCliente(cliente.trim());
        } else {
            venta.setCliente(mesa != null ? "Mesa " + mesa.getNumero() : "Cliente general");
        }
        venta.setUsuario(usuarioRepository.findByUsername(username).orElse(null));

        for (Map.Entry<Long, Integer> item : cantidades.entrySet()) {
            int cantidad = item.getValue() == null ? 0 : item.getValue();
            if (cantidad <= 0) {
                continue;
            }
            Producto producto = productoRepository.findByIdConCategoria(item.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + item.getKey()));

            if (!producto.isActivo()) {
                throw new IllegalStateException(producto.getNombre() + " no está disponible");
            }
            if (producto.getStock() < cantidad) {
                throw new IllegalStateException("Stock insuficiente de " + producto.getNombre()
                        + " (disponible: " + producto.getStock() + ")");
            }

            producto.setStock(producto.getStock() - cantidad);
            venta.agregarDetalle(new DetalleVenta(producto, cantidad));
        }

        if (venta.getDetalles().isEmpty()) {
            throw new IllegalStateException("Agregue al menos un producto a la venta");
        }
        if (mesa != null) {
            mesaService.ocupar(mesa, venta.getFecha());
        }
        return ventaRepository.save(venta);
    }

    /** Pedidos pendientes, en preparación o listos: los que se muestran en la pantalla de pedidos. */
    @Transactional(readOnly = true)
    public List<Venta> pedidosActivos() {
        return ventaRepository.findPedidosPorEstado(
                List.of(EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO));
    }

    /**
     * Avanza el pedido al siguiente estado. Solo se permite el paso esperado,
     * por ejemplo no se puede entregar un pedido que todavía no está listo.
     */
    public void cambiarEstado(Long id, EstadoPedido desde, EstadoPedido hacia) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado: " + id));
        if (venta.getEstado() != desde) {
            throw new IllegalStateException("El pedido #" + id + " está " + venta.getEstado().getEtiqueta().toLowerCase()
                    + "; no se puede marcar como " + hacia.getEtiqueta().toLowerCase());
        }
        venta.setEstado(hacia);
    }

    @Transactional(readOnly = true)
    public BigDecimal totalVendido() {
        return ventaRepository.sumarVentas();
    }

    @Transactional(readOnly = true)
    public long cantidadVentas() {
        return ventaRepository.contarVentas();
    }
}
