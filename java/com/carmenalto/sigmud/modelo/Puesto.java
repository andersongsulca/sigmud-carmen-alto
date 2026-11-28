package com.carmenalto.sigmud.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "puestos")
public class Puesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(length = 80)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPuesto estado = EstadoPuesto.DISPONIBLE;

    @ManyToOne
    @JoinColumn(name = "sector_id", nullable = false)
    private Sector sector;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public EstadoPuesto getEstado() { return estado; }
    public void setEstado(EstadoPuesto estado) { this.estado = estado; }
    public Sector getSector() { return sector; }
    public void setSector(Sector sector) { this.sector = sector; }
}