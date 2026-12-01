package com.cgbeauty.config;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Permite mostrar en la página las fotos que sube la administradora
@Configuration
public class ArchivosConfig implements WebMvcConfigurer {

    @Value("${app.carpeta-fotos}")
    private String carpetaFotos;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String ruta = Path.of(carpetaFotos).toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/fotos/**").addResourceLocations(ruta);
    }
}