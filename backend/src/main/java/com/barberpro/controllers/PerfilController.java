package com.barberpro.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.barberpro.dtos.CambioContrasenaRequest;
import com.barberpro.dtos.PerfilActualizadoResponse;
import com.barberpro.dtos.PerfilRequest;
import com.barberpro.dtos.PerfilResponse;
import com.barberpro.services.PerfilService;

import jakarta.validation.Valid;

/**
 * Perfil del usuario autenticado. Disponible para todos los roles.
 */
@RestController
@RequestMapping("/api/perfil")
@PreAuthorize("isAuthenticated()")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public PerfilResponse obtener(Authentication authentication) {
        return perfilService.obtener(authentication.getName());
    }

    @PutMapping
    public PerfilActualizadoResponse actualizar(@Valid @RequestBody PerfilRequest solicitud,
                                                Authentication authentication) {
        return perfilService.actualizar(authentication.getName(), solicitud);
    }

    @PatchMapping("/password")
    public ResponseEntity<Void> cambiarContrasena(@Valid @RequestBody CambioContrasenaRequest solicitud,
                                                  Authentication authentication) {
        perfilService.cambiarContrasena(authentication.getName(), solicitud);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/foto")
    public PerfilResponse actualizarFoto(@RequestParam("archivo") MultipartFile archivo,
                                         Authentication authentication) {
        return perfilService.actualizarFoto(authentication.getName(), archivo);
    }
}
