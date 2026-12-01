package com.cgbeauty.config;

import com.cgbeauty.model.Usuario;
import com.cgbeauty.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Al encender el proyecto, crea la cuenta de administradora si todavía no existe
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public DatosIniciales(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!repo.existsByEmail(adminEmail)) {
            Usuario admin = new Usuario();
            admin.setNombre("Administradora");
            admin.setTelefono("-");
            admin.setEmail(adminEmail);
            admin.setPassword(encoder.encode(adminPassword));
            admin.setRol("ADMIN");
            repo.save(admin);
            System.out.println(">>> Cuenta de administradora creada: " + adminEmail);
        }
    }
}