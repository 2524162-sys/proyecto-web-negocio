package com.cgbeauty.repository;

import com.cgbeauty.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    // Todas las clientas, ordenadas por nombre
    List<Usuario> findByRolOrderByNombreAsc(String rol);

    // Cuántas clientas hay
    long countByRol(String rol);
}
