package com.cgbeauty.repository;

import com.cgbeauty.model.Cita;
import com.cgbeauty.model.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    // Citas de una clienta (las más nuevas primero)
    List<Cita> findByClientaOrderByFechaHoraDesc(Usuario clienta);

    // Citas por estado, en orden de fecha
    List<Cita> findByEstadoOrderByFechaHoraAsc(String estado);

    // Todas las citas (las más nuevas primero), para el historial
    List<Cita> findAllByOrderByFechaHoraDesc();

    // ¿Ya hay una cita confirmada a esa misma hora?
    boolean existsByFechaHoraAndEstado(LocalDateTime fechaHora, String estado);

    // Igual, pero sin contar una cita en particular (para cuando se edita)
    boolean existsByFechaHoraAndEstadoAndIdNot(LocalDateTime fechaHora, String estado, Long id);

    long countByEstado(String estado);
}
