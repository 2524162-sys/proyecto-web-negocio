package com.cgbeauty.controller;

import com.cgbeauty.repository.ServicioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Catálogo público: cualquiera puede ver los trabajos
@Controller
public class ServicioController {

    private final ServicioRepository repo;

    public ServicioController(ServicioRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/servicios")
    public String catalogo(Model model) {
        model.addAttribute("servicios", repo.findAllByOrderByCategoriaAscNombreAsc());
        return "servicios";
    }
}