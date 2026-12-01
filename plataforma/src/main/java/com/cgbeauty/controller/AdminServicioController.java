package com.cgbeauty.controller;

import com.cgbeauty.model.Servicio;
import com.cgbeauty.repository.ServicioRepository;
import jakarta.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// La administradora agrega, edita y borra trabajos del catálogo
@Controller
@RequestMapping("/admin/servicios")
public class AdminServicioController {

    private final ServicioRepository repo;

    @Value("${app.carpeta-fotos}")
    private String carpetaFotos;

    public AdminServicioController(ServicioRepository repo) {
        this.repo = repo;
    }

    // Los campos que se dejan vacíos se guardan como "nada" (null) y no como texto vacío
    @InitBinder
    public void limpiarTextos(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // Lista de trabajos
    @GetMapping
    public String lista(Model model) {
        model.addAttribute("servicios", repo.findAllByOrderByCategoriaAscNombreAsc());
        return "admin-servicios";
    }

    // Formulario vacío para un trabajo nuevo
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("servicio", new Servicio());
        return "admin-servicio-form";
    }

    // Formulario con los datos de un trabajo para editarlo
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("servicio", repo.findById(id).orElseThrow());
        return "admin-servicio-form";
    }

    // Guarda un trabajo nuevo o editado
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("servicio") Servicio servicio,
                          BindingResult errores,
                          @RequestParam("foto") MultipartFile foto,
                          RedirectAttributes aviso) throws IOException {

        // Si se subió un archivo, revisar que sea imagen
        boolean hayFoto = foto != null && !foto.isEmpty();
        if (hayFoto && (foto.getContentType() == null || !foto.getContentType().startsWith("image/"))) {
            errores.rejectValue("imagen", "tipo", "El archivo debe ser una imagen (jpg, png, webp...)");
        }
        if (errores.hasErrors()) {
            return "admin-servicio-form";
        }

        // Si es edición, conservar la foto anterior (a menos que suban una nueva)
        if (servicio.getId() != null) {
            Servicio anterior = repo.findById(servicio.getId()).orElseThrow();
            if (hayFoto) {
                borrarFoto(anterior.getImagen());
            } else {
                servicio.setImagen(anterior.getImagen());
            }
        }
        if (hayFoto) {
            servicio.setImagen(guardarFoto(foto));
        }

        repo.save(servicio);
        aviso.addFlashAttribute("aviso", "💅 Se guardó \"" + servicio.getNombre() + "\"");
        return "redirect:/admin/servicios";
    }

    // Borra un trabajo
    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes aviso) throws IOException {
        Servicio s = repo.findById(id).orElseThrow();
        borrarFoto(s.getImagen());
        repo.delete(s);
        aviso.addFlashAttribute("aviso", "Se borró \"" + s.getNombre() + "\"");
        return "redirect:/admin/servicios";
    }

    // ===== Ayudantes para las fotos =====

    private String guardarFoto(MultipartFile foto) throws IOException {
        Path carpeta = Path.of(carpetaFotos);
        Files.createDirectories(carpeta);

        // Nombre único para que no se repita, conservando la extensión (.jpg, .png...)
        String original = foto.getOriginalFilename() == null ? "" : foto.getOriginalFilename();
        String extension = original.contains(".")
            ? original.substring(original.lastIndexOf('.')).toLowerCase().replaceAll("[^a-z0-9.]", "")
            : ".jpg";
        String nombre = UUID.randomUUID() + extension;

        try (InputStream datos = foto.getInputStream()) {
            Files.copy(datos, carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        }
        return nombre;
    }

    private void borrarFoto(String nombre) throws IOException {
        if (nombre != null && !nombre.isBlank()) {
            Files.deleteIfExists(Path.of(carpetaFotos).resolve(nombre));
        }
    }
}