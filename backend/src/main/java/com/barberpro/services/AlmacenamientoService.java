package com.barberpro.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.barberpro.exceptions.SolicitudInvalidaException;

/**
 * Guarda las imagenes subidas (fotos de perfil) en el disco y devuelve
 * la URL publica con la que se sirven.
 */
@Service
public class AlmacenamientoService {

    private static final Set<String> TIPOS_PERMITIDOS =
            Set.of("image/jpeg", "image/png", "image/webp");

    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path carpetaPerfiles;
    private final String rutaPublica = "/uploads/perfiles/";

    public AlmacenamientoService(@Value("${barberpro.uploads.dir:uploads}") String directorio)
            throws IOException {
        this.carpetaPerfiles = Paths.get(directorio, "perfiles").toAbsolutePath().normalize();
        Files.createDirectories(carpetaPerfiles);
    }

    /** Guarda la imagen y devuelve su URL relativa (ej: /uploads/perfiles/uuid.jpg). */
    public String guardarFoto(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new SolicitudInvalidaException("La imagen esta vacia");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !TIPOS_PERMITIDOS.contains(tipo)) {
            throw new SolicitudInvalidaException("Formato no permitido. Usa JPG, PNG o WEBP");
        }

        String nombre = UUID.randomUUID() + EXTENSIONES.get(tipo);
        Path destino = carpetaPerfiles.resolve(nombre).normalize();
        if (!destino.getParent().equals(carpetaPerfiles)) {
            throw new SolicitudInvalidaException("Nombre de archivo no valido");
        }

        try {
            archivo.transferTo(destino);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo guardar la imagen", ex);
        }
        return rutaPublica + nombre;
    }

    /** Elimina una foto previa (si pertenece a nuestra carpeta). */
    public void eliminarFoto(String url) {
        if (url == null || !url.startsWith(rutaPublica)) {
            return;
        }
        String nombre = url.substring(rutaPublica.length());
        Path archivo = carpetaPerfiles.resolve(nombre).normalize();
        if (archivo.getParent().equals(carpetaPerfiles)) {
            try {
                Files.deleteIfExists(archivo);
            } catch (IOException ex) {
                // Si no se puede borrar, no es critico.
            }
        }
    }
}
