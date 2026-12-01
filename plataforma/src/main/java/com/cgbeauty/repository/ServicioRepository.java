package com.cgbeauty.repository;

import com.cgbeauty.model.Servicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    // Todos los trabajos, agrupados por categoría y luego por nombre
    List<Servicio> findAllByOrderByCategoriaAscNombreAsc();
}