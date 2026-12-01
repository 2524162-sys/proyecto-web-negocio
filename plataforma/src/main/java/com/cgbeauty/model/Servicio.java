package com.cgbeauty.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Un trabajo/servicio del catálogo (por ejemplo: "Uñas acrílicas coquette")
@Entity
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Escribe el nombre del trabajo")
    private String nombre;

    // Por ejemplo: Uñas, Pestañas, Cejas, Pies...
    @NotBlank(message = "Escribe una categoría")
    private String categoria;

    @Column(length = 2000)
    private String descripcion;

    @NotNull(message = "Escribe el precio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    private Integer precio;          // precio inicial en colones

    @Min(value = 0, message = "La duración no puede ser negativa")
    private Integer duracionMinutos; // duración aproximada

    @Column(length = 2000)
    private String cuidados;         // recomendaciones y cuidados posteriores

    private String imagen;           // nombre del archivo de la foto del diseño

    // ===== Getters y setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }

    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public String getCuidados() { return cuidados; }
    public void setCuidados(String cuidados) { this.cuidados = cuidados; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
}