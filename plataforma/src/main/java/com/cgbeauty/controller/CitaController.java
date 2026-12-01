package com.cgbeauty.controller;

import com.cgbeauty.model.Cita;
import com.cgbeauty.model.Servicio;
import com.cgbeauty.model.Usuario;
import com.cgbeauty.repository.CitaRepository;
import com.cgbeauty.repository.ServicioRepository;
import com.cgbeauty.repository.UsuarioRepository;
import java.security.Principal;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Las clientas piden citas y ven las suyas
@Controller
public class CitaController {

    private final CitaRepository citas;
    private final ServicioRepository servicios;
    private final UsuarioRepository usuarios;

    public CitaController(CitaRepository citas, ServicioRepository servicios, UsuarioRepository usuarios) {
        this.citas = citas;
        this.servicios = servicios;
        this.usuarios = usuarios;
    }

    // Formulario para pedir una cita (se puede llegar con ?servicio=ID desde el catálogo)
    @GetMapping("/reservar")
    public String reservar(@RequestParam(required = false) Long servicio, Model model) {
        model.addAttribute("servicios", servicios.findAllByOrderByCategoriaAscNombreAsc());
        model.addAttribute("servicioElegido", servicio);
        return "reservar";
    }

    @PostMapping("/reservar")
    public String guardar(@RequestParam(required = false) Long servicioId,
                          @RequestParam(required = false)
                          @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaHora,
                          @RequestParam(required = false) String nota,
                          Principal principal, Model model, RedirectAttributes aviso) {

        Servicio servicio = servicioId == null ? null : servicios.findById(servicioId).orElse(null);

        // Revisar errores
        String error = null;
        if (servicio == null) {
            error = "Elige el trabajo que quieres 💅";
        } else if (fechaHora == null) {
            error = "Elige la fecha y la hora de tu cita";
        } else if (fechaHora.isBefore(LocalDateTime.now())) {
            error = "Esa fecha ya pasó. Elige una fecha futura.";
        } else if (citas.existsByFechaHoraAndEstado(fechaHora, "CONFIRMADA")) {
            error = "Ese horario ya está ocupado. Elige otra hora, por favor.";
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("servicios", servicios.findAllByOrderByCategoriaAscNombreAsc());
            model.addAttribute("servicioElegido", servicioId);
            model.addAttribute("fechaHora", fechaHora);
            model.addAttribute("nota", nota);
            return "reservar";
        }

        Usuario clienta = usuarios.findByEmail(principal.getName()).orElseThrow();
        Cita cita = new Cita();
        cita.setClienta(clienta);
        cita.setServicioNombre(servicio.getNombre());
        cita.setServicioPrecio(servicio.getPrecio());
        cita.setFechaHora(fechaHora);
        cita.setNota(nota == null || nota.isBlank() ? null : nota.trim());
        citas.save(cita);

        aviso.addFlashAttribute("aviso", "🎀 ¡Listo! Tu cita quedó pendiente. Te avisaremos cuando la aceptemos.");
        return "redirect:/mis-citas";
    }

    @GetMapping("/mis-citas")
    public String misCitas(Principal principal, Model model) {
        Usuario clienta = usuarios.findByEmail(principal.getName()).orElseThrow();
        model.addAttribute("citas", citas.findByClientaOrderByFechaHoraDesc(clienta));
        return "mis-citas";
    }

    @PostMapping("/mis-citas/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal, RedirectAttributes aviso) {
        Cita cita = citas.findById(id).orElseThrow();
        // Solo la dueña de la cita puede cancelarla
        if (cita.getClienta().getEmail().equals(principal.getName()) && cita.isCancelable()) {
            cita.setEstado("CANCELADA");
            citas.save(cita);
            aviso.addFlashAttribute("aviso", "Tu cita se canceló.");
        }
        return "redirect:/mis-citas";
    }
}