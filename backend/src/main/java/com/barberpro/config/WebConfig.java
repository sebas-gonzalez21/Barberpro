package com.barberpro.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sirve las imagenes subidas. La URL /uploads/** se mapea a la carpeta
 * configurada en el disco (por defecto ./uploads).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String directorioUploads;

    public WebConfig(@Value("${barberpro.uploads.dir:uploads}") String directorioUploads) {
        this.directorioUploads = directorioUploads;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path base = Paths.get(directorioUploads).toAbsolutePath().normalize();
        String ubicacion = base.toUri().toString();
        if (!ubicacion.endsWith("/")) {
            ubicacion = ubicacion + "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(ubicacion);
    }
}
