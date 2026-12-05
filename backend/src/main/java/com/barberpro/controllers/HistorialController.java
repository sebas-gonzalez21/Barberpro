package com.barberpro.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.barberpro.dtos.CitaResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.services.HistorialService;

@RestController
@RequestMapping("/api/historial")
public class HistorialController {

    private final HistorialService historialService;

    public HistorialController(HistorialService historialService) {
        this.historialService = historialService;
    }

    /** Historial propio (administrador: todo; barbero y cliente: lo suyo). */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public PaginaResponse<CitaResponse> propio(Pageable pageable, Authentication authentication) {
        return historialService.propio(authentication.getName(), pageable);
    }

    @GetMapping("/cliente/{clienteId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE')")
    public PaginaResponse<CitaResponse> porCliente(@PathVariable Integer clienteId,
                                                   Pageable pageable,
                                                   Authentication authentication) {
        return historialService.porCliente(clienteId, authentication.getName(), pageable);
    }

    @GetMapping("/barbero/{barberoId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public PaginaResponse<CitaResponse> porBarbero(@PathVariable Integer barberoId,
                                                   Pageable pageable,
                                                   Authentication authentication) {
        return historialService.porBarbero(barberoId, authentication.getName(), pageable);
    }
}
