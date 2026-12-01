package com.cgbeauty.controller;

import java.security.Principal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Datos que TODAS las páginas pueden usar (por ejemplo, para el menú)
@ControllerAdvice
public class DatosGlobales {

    @ModelAttribute("conSesion")
    public boolean conSesion(Principal principal) {
        return principal != null;
    }

    @ModelAttribute("esAdmin")
    public boolean esAdmin(Principal principal) {
        return principal instanceof Authentication auth
            && auth.getAuthorities().stream()
                   .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_ADMIN"));
    }
}