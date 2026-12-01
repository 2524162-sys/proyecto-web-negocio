package com.cgbeauty.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Escribe tu nombre")
    private String nombre;

    @NotBlank(message = "Escribe tu teléfono")
    private String telefono;

    @NotBlank(message = "Escribe tu correo")
    @Email(message = "Ese correo no es válido")
    @Column(unique = true)
    private String email;

    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    // "CLIENTA" o "ADMIN"
    private String rol = "CLIENTA";

    // ===== Tarjeta de fidelidad =====
    private int sellos = 0;                 // de 0 a 8
    private boolean premio35Usado = false;  // ¿ya usó el 35% en esta tarjeta?

    private LocalDate fechaRegistro = LocalDate.now();

    // ===== Getters y setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public int getSellos() { return sellos; }
    public void setSellos(int sellos) { this.sellos = sellos; }

    public boolean isPremio35Usado() { return premio35Usado; }
    public void setPremio35Usado(boolean premio35Usado) { this.premio35Usado = premio35Usado; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}