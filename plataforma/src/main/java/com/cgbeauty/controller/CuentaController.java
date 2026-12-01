package com.cgbeauty.controller;

import com.cgbeauty.model.Usuario;
import com.cgbeauty.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CuentaController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public CuentaController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String guardarRegistro(@Valid @ModelAttribute("usuario") Usuario usuario,
                                  BindingResult errores) {
        if (usuario.getEmail() != null) {
            usuario.setEmail(usuario.getEmail().trim().toLowerCase());
            if (repo.existsByEmail(usuario.getEmail())) {
                errores.rejectValue("email", "repetido", "Ya existe una cuenta con ese correo");
            }
        }
        if (errores.hasErrors()) {
            return "registro"; // vuelve a mostrar el formulario con los errores
        }

        // Por seguridad, aunque alguien intente mandar otros datos:
        usuario.setId(null);
        usuario.setRol("CLIENTA");
        usuario.setSellos(0);
        usuario.setPremio35Usado(false);
        usuario.setPassword(encoder.encode(usuario.getPassword()));

        repo.save(usuario);
        return "redirect:/login?registrada";
    }
}