package com.example.caffeto.repository;

import com.example.caffeto.model.EstadoPedido;
import com.example.caffeto.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    @Query("select distinct v from Venta v left join fetch v.detalles d left join fetch d.producto order by v.fecha desc")
    List<Venta> findAllConDetalles();

    @Query("select v from Venta v left join fetch v.detalles d left join fetch d.producto where v.id = :id")
    Optional<Venta> findByIdConDetalles(Long id);

    /** Pedidos que la cocina todavía no termina de entregar, del más antiguo al más reciente. */
    @Query("select distinct v from Venta v left join fetch v.detalles d left join fetch d.producto "
            + "where v.estado in :estados order by v.fecha asc")
    List<Venta> findPedidosPorEstado(java.util.Collection<EstadoPedido> estados);

    /** Pedidos de una mesa desde que se ocupó. */
    @Query("select v from Venta v where v.mesa.id = :mesaId and v.fecha >= :desde")
    List<Venta> findByMesaDesde(Long mesaId, java.time.LocalDateTime desde);

    @Query("select coalesce(sum(v.total), 0) from Venta v")
    BigDecimal sumarVentas();

    @Query("select count(v) from Venta v")
    long contarVentas();
}
