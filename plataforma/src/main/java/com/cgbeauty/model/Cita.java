package com.cgbeauty.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

// Una cita que pide una clienta. Queda PENDIENTE hasta que la administradora la acepta.
@Entity
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Usuario clienta;

    // Se guarda el nombre y precio del trabajo tal como estaban al reservar
    private String servicioNombre;
    private Integer servicioPrecio;

    private LocalDateTime fechaHora;

    @Column(length = 1000)
    private String nota;

    // PENDIENTE, CONFIRMADA, RECHAZADA o CANCELADA
    private String estado = "PENDIENTE";

    private LocalDateTime creada = LocalDateTime.now();

    // ===== Getters y setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getClienta() { return clienta; }
    public void setClienta(Usuario clienta) { this.clienta = clienta; }

    public String getServicioNombre() { return servicioNombre; }
    public void setServicioNombre(String servicioNombre) { this.servicioNombre = servicioNombre; }

    public Integer getServicioPrecio() { return servicioPrecio; }
    public void setServicioPrecio(Integer servicioPrecio) { this.servicioPrecio = servicioPrecio; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getCreada() { return creada; }
    public void setCreada(LocalDateTime creada) { this.creada = creada; }

    // ¿La clienta todavía puede cancelarla?
    public boolean isCancelable() {
        return (estado.equals("PENDIENTE") || estado.equals("CONFIRMADA"))
            && fechaHora.isAfter(LocalDateTime.now());
    }
}