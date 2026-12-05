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
import org.springframework.web.bind.annotation.RestController;

import com.barberpro.dtos.PagoRequest;
import com.barberpro.dtos.PagoResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.services.PagoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public ResponseEntity<PagoResponse> registrar(@Valid @RequestBody PagoRequest solicitud,
                                                  Authentication authentication) {
        PagoResponse creado = pagoService.registrar(solicitud, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public PaginaResponse<PagoResponse> listar(Pageable pageable,
                                               Authentication authentication) {
        return pagoService.listar(authentication.getName(), pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public PagoResponse obtener(@PathVariable Integer id, Authentication authentication) {
        return pagoService.obtener(id, authentication.getName());
    }

    @PatchMapping("/{id}/anular")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PagoResponse anular(@PathVariable Integer id, Authentication authentication) {
        return pagoService.anular(id, authentication.getName());
    }
}
