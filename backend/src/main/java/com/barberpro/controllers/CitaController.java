package com.barberpro.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.barberpro.dtos.CambioEstadoRequest;
import com.barberpro.dtos.CitaRequest;
import com.barberpro.dtos.CitaResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.services.CitaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CitaResponse> crear(@Valid @RequestBody CitaRequest solicitud,
                                              Authentication authentication) {
        CitaResponse creada = citaService.crear(solicitud, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public PaginaResponse<CitaResponse> listar(@RequestParam(required = false) Integer barberoId,
                                               @RequestParam(required = false) Integer clienteId,
                                               Pageable pageable,
                                               Authentication authentication) {
        return citaService.listar(barberoId, clienteId, authentication.getName(), pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public CitaResponse obtener(@PathVariable Integer id, Authentication authentication) {
        return citaService.obtener(id, authentication.getName());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("isAuthenticated()")
    public CitaResponse cambiarEstado(@PathVariable Integer id,
                                      @Valid @RequestBody CambioEstadoRequest solicitud,
                                      Authentication authentication) {
        return citaService.cambiarEstado(id, solicitud.estado(), authentication.getName());
    }
}
