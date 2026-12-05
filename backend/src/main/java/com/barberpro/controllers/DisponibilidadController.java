package com.barberpro.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.barberpro.dtos.DisponibilidadRequest;
import com.barberpro.dtos.DisponibilidadResponse;
import com.barberpro.services.DisponibilidadService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/disponibilidad")
public class DisponibilidadController {

    private final DisponibilidadService disponibilidadService;

    public DisponibilidadController(DisponibilidadService disponibilidadService) {
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<DisponibilidadResponse> listarPorBarbero(@RequestParam Integer barberoId) {
        return disponibilidadService.listarPorBarbero(barberoId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public DisponibilidadResponse obtener(@PathVariable Integer id) {
        return disponibilidadService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<DisponibilidadResponse> crear(@Valid @RequestBody DisponibilidadRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(disponibilidadService.crear(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public DisponibilidadResponse actualizar(@PathVariable Integer id,
                                             @Valid @RequestBody DisponibilidadRequest solicitud) {
        return disponibilidadService.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        disponibilidadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
