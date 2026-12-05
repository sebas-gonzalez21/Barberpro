package com.barberpro.controllers;

import org.springframework.data.domain.Pageable;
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

import com.barberpro.dtos.PaginaResponse;
import com.barberpro.dtos.ServicioRequest;
import com.barberpro.dtos.ServicioResponse;
import com.barberpro.services.ServicioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    /** Cualquier usuario autenticado puede ver el catalogo de servicios. */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public PaginaResponse<ServicioResponse> listar(@RequestParam(required = false) String buscar,
                                                   @RequestParam(defaultValue = "false") boolean soloActivos,
                                                   Pageable pageable) {
        return servicioService.listar(buscar, soloActivos, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ServicioResponse obtener(@PathVariable Integer id) {
        return servicioService.obtener(id);
    }

    /** Solo el administrador crea y modifica servicios. */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ServicioResponse> crear(@Valid @RequestBody ServicioRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioService.crear(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioResponse actualizar(@PathVariable Integer id,
                                       @Valid @RequestBody ServicioRequest solicitud) {
        return servicioService.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
