package com.example.caffeto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Size(max = 80, message = "Máximo 80 caracteres")
    @Column(length = 80)
    private String cliente;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    /**
     * Estado del pedido en cocina. Las ventas anteriores a este módulo quedan sin estado
     * y se muestran como entregadas.
     */
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20)")
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    /** Mesa del pedido; vacía si es para llevar o en barra. */
    @ManyToOne
    @JoinColumn(name = "mesa_id")
    private Mesa mesa;

    /** Usuario (cajero, mesero o administrador) que registró la venta. */
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles = new ArrayList<>();

    public Venta() {}

    /** Agrega una línea al detalle y actualiza el total. */
    public void agregarDetalle(DetalleVenta detalle) {
        detalle.setVenta(this);
        detalles.add(detalle);
        total = total.add(detalle.getSubtotal());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public EstadoPedido getEstado() { return estado == null ? EstadoPedido.ENTREGADO : estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public Mesa getMesa() { return mesa; }
    public void setMesa(Mesa mesa) { this.mesa = mesa; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }
}
