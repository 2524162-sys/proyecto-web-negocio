package com.cgbeauty.controller;

import com.cgbeauty.model.Cita;
import com.cgbeauty.repository.CitaRepository;
import com.cgbeauty.repository.ServicioRepository;
import com.cgbeauty.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Dashboard: resumen del negocio para la administradora
@Controller
public class AdminDashboardController {

    private final UsuarioRepository usuarios;
    private final CitaRepository citas;
    private final ServicioRepository servicios;

    public AdminDashboardController(UsuarioRepository usuarios, CitaRepository citas, ServicioRepository servicios) {
        this.usuarios = usuarios;
        this.citas = citas;
        this.servicios = servicios;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDate hoy = ahora.toLocalDate();
        YearMonth esteMes = YearMonth.from(hoy);

        List<Cita> confirmadas = citas.findByEstadoOrderByFechaHoraAsc("CONFIRMADA");
        List<Cita> pendientes = citas.findByEstadoOrderByFechaHoraAsc("PENDIENTE");

        // Citas aceptadas de hoy
        List<Cita> deHoy = confirmadas.stream()
            .filter(c -> c.getFechaHora().toLocalDate().equals(hoy))
            .toList();

        // Próximas citas aceptadas (desde ahora)
        long proximas = confirmadas.stream().filter(c -> c.getFechaHora().isAfter(ahora)).count();

        // Ingresos estimados del mes: suma de los precios de las citas aceptadas de este mes
        int ingresosMes = confirmadas.stream()
            .filter(c -> YearMonth.from(c.getFechaHora()).equals(esteMes))
            .mapToInt(c -> c.getServicioPrecio() == null ? 0 : c.getServicioPrecio())
            .sum();

        // Clientas con premio disponible (35% o 50%)
        long conPremio = usuarios.findByRolOrderByNombreAsc("CLIENTA").stream()
            .filter(u -> u.getSellos() >= 8 || (u.getSellos() >= 4 && !u.isPremio35Usado()))
            .count();

        model.addAttribute("totalClientas", usuarios.countByRol("CLIENTA"));
        model.addAttribute("totalTrabajos", servicios.count());
        model.addAttribute("totalPendientes", pendientes.size());
        model.addAttribute("totalHoy", deHoy.size());
        model.addAttribute("totalProximas", proximas);
        model.addAttribute("conPremio", conPremio);
        model.addAttribute("ingresosMes", ingresosMes);
        model.addAttribute("citasHoy", deHoy);
        model.addAttribute("pendientes", pendientes.stream().limit(5).toList());
        return "admin-dashboard";
    }
}
