package com.cgbeauty.controller;

import com.cgbeauty.model.Cita;
import com.cgbeauty.model.Servicio;
import com.cgbeauty.model.Usuario;
import com.cgbeauty.repository.CitaRepository;
import com.cgbeauty.repository.ServicioRepository;
import com.cgbeauty.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// CRUD de citas: la administradora las crea, ve, edita, acepta, rechaza y borra
@Controller
@RequestMapping("/admin/citas")
public class AdminCitaController {

    private static final List<String> ESTADOS = List.of("PENDIENTE", "CONFIRMADA", "RECHAZADA", "CANCELADA");

    private final CitaRepository citas;
    private final UsuarioRepository usuarios;
    private final ServicioRepository servicios;

    public AdminCitaController(CitaRepository citas, UsuarioRepository usuarios, ServicioRepository servicios) {
        this.citas = citas;
        this.usuarios = usuarios;
        this.servicios = servicios;
    }

    // ===== MOSTRAR (Read) =====
    @GetMapping
    public String lista(Model model) {
        LocalDateTime ahora = LocalDateTime.now();

        model.addAttribute("pendientes", citas.findByEstadoOrderByFechaHoraAsc("PENDIENTE"));
        model.addAttribute("proximas", citas.findByEstadoOrderByFechaHoraAsc("CONFIRMADA").stream()
            .filter(c -> c.getFechaHora().isAfter(ahora))
            .toList());

        List<Cita> historial = citas.findAllByOrderByFechaHoraDesc().stream()
            .filter(c -> !c.getEstado().equals("PENDIENTE"))
            .filter(c -> !(c.getEstado().equals("CONFIRMADA") && c.getFechaHora().isAfter(ahora)))
            .limit(30)
            .toList();
        model.addAttribute("historial", historial);

        return "admin-citas";
    }

    // ===== CREAR (Create): formulario vacío =====
    @GetMapping("/nueva")
    public String nueva(Model model) {
        prepararFormulario(model, null, null, null, null, null, "CONFIRMADA", null);
        return "admin-cita-form";
    }

    // ===== EDITAR (Update): formulario con los datos de la cita =====
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Cita c = citas.findById(id).orElseThrow();
        prepararFormulario(model, c.getId(), c.getClienta().getId(), null,
                           c.getFechaHora(), c.getNota(), c.getEstado(), c.getServicioNombre());
        return "admin-cita-form";
    }

    // ===== Guardar (sirve para crear y para editar) =====
    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Long id,
                          @RequestParam(required = false) Long clientaId,
                          @RequestParam(required = false) Long servicioId,
                          @RequestParam(required = false)
                          @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaHora,
                          @RequestParam(required = false) String nota,
                          @RequestParam(defaultValue = "PENDIENTE") String estado,
                          Model model, RedirectAttributes aviso) {

        Cita cita = id == null ? new Cita() : citas.findById(id).orElseThrow();
        Usuario clienta = clientaId == null ? null
            : usuarios.findById(clientaId).filter(u -> u.getRol().equals("CLIENTA")).orElse(null);
        Servicio servicio = servicioId == null ? null : servicios.findById(servicioId).orElse(null);

        String error = null;
        if (clienta == null) {
            error = "Elige a la clienta";
        } else if (id == null && servicio == null) {
            error = "Elige el trabajo";
        } else if (fechaHora == null) {
            error = "Elige la fecha y la hora";
        } else if (!ESTADOS.contains(estado)) {
            error = "Elige un estado válido";
        } else if (estado.equals("CONFIRMADA")
                && citas.existsByFechaHoraAndEstadoAndIdNot(fechaHora, "CONFIRMADA", id == null ? -1L : id)) {
            error = "Ya hay otra cita aceptada a esa misma hora";
        }

        if (error != null) {
            model.addAttribute("error", error);
            prepararFormulario(model, id, clientaId, servicioId, fechaHora, nota, estado, cita.getServicioNombre());
            return "admin-cita-form";
        }

        cita.setClienta(clienta);
        if (servicio != null) {
            cita.setServicioNombre(servicio.getNombre());
            cita.setServicioPrecio(servicio.getPrecio());
        }
        cita.setFechaHora(fechaHora);
        cita.setNota(nota == null || nota.isBlank() ? null : nota.trim());
        cita.setEstado(estado);
        citas.save(cita);

        aviso.addFlashAttribute("aviso", (id == null ? "📅 Se creó la cita de " : "✏️ Se guardaron los cambios de la cita de ")
            + clienta.getNombre());
        return "redirect:/admin/citas";
    }

    // ===== BORRAR (Delete) =====
    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes aviso) {
        Cita c = citas.findById(id).orElseThrow();
        citas.delete(c);
        aviso.addFlashAttribute("aviso", "Se borró la cita de " + c.getClienta().getNombre());
        return "redirect:/admin/citas";
    }

    // ===== Aceptar y rechazar =====

    @PostMapping("/{id}/aceptar")
    public String aceptar(@PathVariable Long id, RedirectAttributes aviso) {
        Cita cita = citas.findById(id).orElseThrow();
        if (citas.existsByFechaHoraAndEstado(cita.getFechaHora(), "CONFIRMADA")) {
            aviso.addFlashAttribute("aviso", "⚠️ Ya tienes otra cita aceptada a esa misma hora.");
        } else if (cita.getEstado().equals("PENDIENTE")) {
            cita.setEstado("CONFIRMADA");
            citas.save(cita);
            aviso.addFlashAttribute("aviso", "✅ Aceptaste la cita de " + cita.getClienta().getNombre());
        }
        return "redirect:/admin/citas";
    }

    @PostMapping("/{id}/rechazar")
    public String rechazar(@PathVariable Long id, RedirectAttributes aviso) {
        Cita cita = citas.findById(id).orElseThrow();
        if (cita.getEstado().equals("PENDIENTE") || cita.getEstado().equals("CONFIRMADA")) {
            cita.setEstado("RECHAZADA");
            citas.save(cita);
            aviso.addFlashAttribute("aviso", "Rechazaste la cita de " + cita.getClienta().getNombre());
        }
        return "redirect:/admin/citas";
    }

    // ===== Ayudante: datos que necesita el formulario =====
    private void prepararFormulario(Model model, Long id, Long clientaId, Long servicioId,
                                    LocalDateTime fechaHora, String nota, String estado, String servicioActual) {
        model.addAttribute("clientas", usuarios.findByRolOrderByNombreAsc("CLIENTA"));
        model.addAttribute("servicios", servicios.findAllByOrderByCategoriaAscNombreAsc());
        model.addAttribute("estados", ESTADOS);
        model.addAttribute("id", id);
        model.addAttribute("clientaId", clientaId);
        model.addAttribute("servicioId", servicioId);
        model.addAttribute("fechaHora", fechaHora);
        model.addAttribute("nota", nota);
        model.addAttribute("estado", estado);
        model.addAttribute("servicioActual", servicioActual);
    }
}
