package com.cgbeauty.controller;

import com.cgbeauty.model.Usuario;
import com.cgbeauty.repository.UsuarioRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TarjetaController {

    private final UsuarioRepository repo;

    public TarjetaController(UsuarioRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/mi-tarjeta")
    public String miTarjeta(Principal principal, Model model) {
        Usuario u = repo.findByEmail(principal.getName()).orElseThrow();

        int sellos = u.getSellos();
        String mensaje;
        String premio = null;

        if (sellos >= 8) {
            premio = "50%";
            mensaje = "💗 ¡Lo lograste! Completaste tu tarjeta.";
        } else if (sellos >= 4 && !u.isPremio35Usado()) {
            premio = "35%";
            mensaje = "🎉 ¡Premio desbloqueado!";
        } else if (sellos < 4) {
            mensaje = "Te faltan " + (4 - sellos) + " sellos para tu 35% de descuento.";
        } else {
            mensaje = "Te faltan " + (8 - sellos) + " sellos para tu 50% de descuento.";
        }

        model.addAttribute("usuario", u);
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("premio", premio);
        return "mi-tarjeta";
    }
}