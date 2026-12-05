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

import com.barberpro.dtos.BarberoRequest;
import com.barberpro.dtos.BarberoResponse;
import com.barberpro.dtos.BarberoUpdateRequest;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.services.BarberoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/barberos")
public class BarberoController {

    private final BarberoService barberoService;

    public BarberoController(BarberoService barberoService) {
        this.barberoService = barberoService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public PaginaResponse<BarberoResponse> listar(@RequestParam(required = false) String buscar,
                                                  @RequestParam(defaultValue = "false") boolean soloActivos,
                                                  Pageable pageable) {
        return barberoService.listar(buscar, soloActivos, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public BarberoResponse obtener(@PathVariable Integer id) {
        return barberoService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<BarberoResponse> crear(@Valid @RequestBody BarberoRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(barberoService.crear(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public BarberoResponse actualizar(@PathVariable Integer id,
                                      @Valid @RequestBody BarberoUpdateRequest solicitud) {
        return barberoService.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        barberoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
