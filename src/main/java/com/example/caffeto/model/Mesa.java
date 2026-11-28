package com.example.caffeto.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Mesa del local. Se ocupa al registrar un pedido y la libera el mesero cuando los clientes se retiran. */
@Entity
@Table(name = "mesas")
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer numero;

    /** Salón o Terraza. */
    @Column(nullable = false, length = 30)
    private String zona;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false)
    private boolean ocupada = false;

    @Column(name = "ocupada_desde")
    private LocalDateTime ocupadaDesde;

    public Mesa() {}

    public Mesa(Integer numero, String zona, Integer capacidad) {
        this.numero = numero;
        this.zona = zona;
        this.capacidad = capacidad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
    public boolean isOcupada() { return ocupada; }
    public void setOcupada(boolean ocupada) { this.ocupada = ocupada; }
    public LocalDateTime getOcupadaDesde() { return ocupadaDesde; }
    public void setOcupadaDesde(LocalDateTime ocupadaDesde) { this.ocupadaDesde = ocupadaDesde; }
}
