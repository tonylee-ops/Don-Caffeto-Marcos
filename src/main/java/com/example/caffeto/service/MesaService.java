package com.example.caffeto.service;

import com.example.caffeto.model.EstadoPedido;
import com.example.caffeto.model.Mesa;
import com.example.caffeto.model.Venta;
import com.example.caffeto.repository.MesaRepository;
import com.example.caffeto.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MesaService {

    private final MesaRepository mesaRepository;
    private final VentaRepository ventaRepository;

    public MesaService(MesaRepository mesaRepository, VentaRepository ventaRepository) {
        this.mesaRepository = mesaRepository;
        this.ventaRepository = ventaRepository;
    }

    /** Datos de una mesa para el panel: pedidos en curso y consumo desde que se ocupó. */
    public static class MesaResumen {
        private final Mesa mesa;
        private final long pedidosEnCurso;
        private final long pedidosListos;
        private final BigDecimal consumo;

        public MesaResumen(Mesa mesa, long pedidosEnCurso, long pedidosListos, BigDecimal consumo) {
            this.mesa = mesa;
            this.pedidosEnCurso = pedidosEnCurso;
            this.pedidosListos = pedidosListos;
            this.consumo = consumo;
        }

        public Mesa getMesa() { return mesa; }
        public long getPedidosEnCurso() { return pedidosEnCurso; }
        public long getPedidosListos() { return pedidosListos; }
        public BigDecimal getConsumo() { return consumo; }
    }

    @Transactional(readOnly = true)
    public List<Mesa> listar() {
        return mesaRepository.findAllByOrderByNumeroAsc();
    }

    @Transactional(readOnly = true)
    public List<MesaResumen> panel() {
        return mesaRepository.findAllByOrderByNumeroAsc().stream().map(m -> {
            if (!m.isOcupada()) {
                return new MesaResumen(m, 0, 0, BigDecimal.ZERO);
            }
            List<Venta> ventas = pedidosDeLaOcupacion(m);
            long enCurso = ventas.stream().filter(v -> v.getEstado() != EstadoPedido.ENTREGADO).count();
            long listos = ventas.stream().filter(v -> v.getEstado() == EstadoPedido.LISTO).count();
            BigDecimal consumo = ventas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            return new MesaResumen(m, enCurso, listos, consumo);
        }).toList();
    }

    @Transactional(readOnly = true)
    public Mesa buscar(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada: " + id));
    }

    /**
     * Marca la mesa como ocupada (si todavía estaba libre). Lo usa el registro de pedidos,
     * que pasa la hora del pedido para que ese pedido cuente dentro de la ocupación.
     */
    public void ocupar(Mesa mesa, LocalDateTime desde) {
        if (!mesa.isOcupada()) {
            mesa.setOcupada(true);
            mesa.setOcupadaDesde(desde);
        }
    }

    /** Libera la mesa. No se permite mientras tenga pedidos sin entregar. */
    public void liberar(Long id) {
        Mesa mesa = buscar(id);
        boolean pendientes = pedidosDeLaOcupacion(mesa).stream()
                .anyMatch(v -> v.getEstado() != EstadoPedido.ENTREGADO);
        if (pendientes) {
            throw new IllegalStateException("La mesa " + mesa.getNumero() + " todavía tiene pedidos sin entregar");
        }
        mesa.setOcupada(false);
        mesa.setOcupadaDesde(null);
    }

    private List<Venta> pedidosDeLaOcupacion(Mesa m) {
        if (m.getOcupadaDesde() == null) {
            return List.of();
        }
        // Margen de unos segundos para los pedidos registrados antes de esta corrección
        return ventaRepository.findByMesaDesde(m.getId(), m.getOcupadaDesde().minusSeconds(5));
    }
}
