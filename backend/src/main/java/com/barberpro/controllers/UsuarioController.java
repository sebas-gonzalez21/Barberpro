package com.barberpro.controllers;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.barberpro.entities.Usuario;
import com.barberpro.repositories.UsuarioRepository;

/**
 * Datos del usuario autenticado. Ruta protegida: requiere token JWT.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/yo")
    public Map<String, Object> usuarioActual(Authentication authentication) {
        Usuario usuario = usuarioRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado"));

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("correo", usuario.getCorreo());
        respuesta.put("nombreCompleto", usuario.getNombreCompleto());
        respuesta.put("rol", usuario.getRol().getNombre());
        respuesta.put("fotoPerfil", usuario.getFotoPerfil());
        return respuesta;
    }
}
