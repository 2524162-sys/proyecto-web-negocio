package com.cgbeauty.controller;

import com.cgbeauty.model.Usuario;
import com.cgbeauty.repository.CitaRepository;
import com.cgbeauty.repository.UsuarioRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// CRUD de clientas + sellos y premios. Solo entra la administradora (ver SeguridadConfig)
@Controller
@RequestMapping("/admin/clientas")
public class AdminController {

    private final UsuarioRepository repo;
    private final CitaRepository citas;
    private final PasswordEncoder encoder;

    public AdminController(UsuarioRepository repo, CitaRepository citas, PasswordEncoder encoder) {
        this.repo = repo;
        this.citas = citas;
        this.encoder = encoder;
    }

    // Los campos vacíos del formulario llegan como "nada" (null)
    @InitBinder
    public void limpiarTextos(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // ===== MOSTRAR (Read): lista de clientas =====
    @GetMapping
    public String lista(@RequestParam(required = false) String buscar, Model model) {
        List<Usuario> clientas = repo.findByRolOrderByNombreAsc("CLIENTA");

        long conPremio = clientas.stream().filter(this::tienePremio).count();
        model.addAttribute("totalClientas", clientas.size());
        model.addAttribute("conPremio", conPremio);

        if (buscar != null && !buscar.isBlank()) {
            String b = buscar.trim().toLowerCase();
            clientas = clientas.stream()
                .filter(c -> c.getNombre().toLowerCase().contains(b)
                          || c.getTelefono().contains(b)
                          || c.getEmail().contains(b))
                .toList();
        }

        model.addAttribute("clientas", clientas);
        model.addAttribute("buscar", buscar);
        return "admin-clientas";
    }

    // ===== CREAR (Create): formulario vacío =====
    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "admin-clienta-form";
    }

    // ===== EDITAR (Update): formulario con los datos de la clienta =====
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Usuario c = buscarClienta(id);
        c.setPassword(null); // la contraseña nunca se muestra
        model.addAttribute("usuario", c);
        return "admin-clienta-form";
    }

    // ===== Guardar (sirve para crear y para editar) =====
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuario") Usuario form, BindingResult errores,
                          RedirectAttributes aviso) {
        boolean esNueva = form.getId() == null;

        if (form.getEmail() != null) {
            form.setEmail(form.getEmail().toLowerCase());
            repo.findByEmail(form.getEmail())
                .filter(otra -> !otra.getId().equals(form.getId()))
                .ifPresent(otra -> errores.rejectValue("email", "repetido", "Ya existe una cuenta con ese correo"));
        }
        if (esNueva && form.getPassword() == null) {
            errores.rejectValue("password", "requerida", "Escribe una contraseña para la clienta");
        }
        if (form.getSellos() < 0 || form.getSellos() > 8) {
            errores.rejectValue("sellos", "rango", "Los sellos van de 0 a 8");
        }
        if (errores.hasErrors()) {
            return "admin-clienta-form";
        }

        Usuario c = esNueva ? new Usuario() : buscarClienta(form.getId());
        c.setNombre(form.getNombre());
        c.setTelefono(form.getTelefono());
        c.setEmail(form.getEmail());
        c.setSellos(form.getSellos());
        c.setPremio35Usado(form.isPremio35Usado());
        c.setRol("CLIENTA");
        if (form.getPassword() != null) {
            c.setPassword(encoder.encode(form.getPassword()));
        }
        repo.save(c);

        aviso.addFlashAttribute("aviso", (esNueva ? "🎀 Se creó la clienta " : "✏️ Se guardaron los cambios de ") + c.getNombre());
        return "redirect:/admin/clientas";
    }

    // ===== BORRAR (Delete) =====
    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes aviso) {
        Usuario c = buscarClienta(id);
        citas.deleteAll(citas.findByClientaOrderByFechaHoraDesc(c)); // primero sus citas
        repo.delete(c);
        aviso.addFlashAttribute("aviso", "Se borró a " + c.getNombre() + " y sus citas");
        return "redirect:/admin/clientas";
    }

    // ===== Sellos y premios =====

    @PostMapping("/{id}/sello")
    public String agregarSello(@PathVariable Long id, RedirectAttributes aviso) {
        Usuario c = buscarClienta(id);
        if (c.getSellos() < 8) {
            c.setSellos(c.getSellos() + 1);
            repo.save(c);
            aviso.addFlashAttribute("aviso", "🩷 Sello agregado a " + c.getNombre() + " (" + c.getSellos() + "/8)");
        } else {
            aviso.addFlashAttribute("aviso", c.getNombre() + " ya tiene la tarjeta llena. Usa su premio del 50%.");
        }
        return "redirect:/admin/clientas";
    }

    @PostMapping("/{id}/quitar-sello")
    public String quitarSello(@PathVariable Long id, RedirectAttributes aviso) {
        Usuario c = buscarClienta(id);
        if (c.getSellos() > 0) {
            c.setSellos(c.getSellos() - 1);
            if (c.getSellos() < 4) {
                c.setPremio35Usado(false);
            }
            repo.save(c);
            aviso.addFlashAttribute("aviso", "Se quitó un sello a " + c.getNombre() + " (" + c.getSellos() + "/8)");
        }
        return "redirect:/admin/clientas";
    }

    @PostMapping("/{id}/usar-35")
    public String usar35(@PathVariable Long id, RedirectAttributes aviso) {
        Usuario c = buscarClienta(id);
        if (c.getSellos() >= 4 && !c.isPremio35Usado()) {
            c.setPremio35Usado(true);
            repo.save(c);
            aviso.addFlashAttribute("aviso", "🎉 " + c.getNombre() + " usó su 35% de descuento");
        }
        return "redirect:/admin/clientas";
    }

    @PostMapping("/{id}/usar-50")
    public String usar50(@PathVariable Long id, RedirectAttributes aviso) {
        Usuario c = buscarClienta(id);
        if (c.getSellos() >= 8) {
            c.setSellos(0);
            c.setPremio35Usado(false);
            repo.save(c);
            aviso.addFlashAttribute("aviso", "💗 " + c.getNombre() + " usó su 50%. Su tarjeta empezó de nuevo (0/8)");
        }
        return "redirect:/admin/clientas";
    }

    // ===== Ayudantes =====

    private Usuario buscarClienta(Long id) {
        return repo.findById(id)
            .filter(u -> u.getRol().equals("CLIENTA"))
            .orElseThrow();
    }

    private boolean tienePremio(Usuario c) {
        return c.getSellos() >= 8 || (c.getSellos() >= 4 && !c.isPremio35Usado());
    }
}
