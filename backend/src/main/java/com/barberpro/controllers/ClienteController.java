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

import com.barberpro.dtos.ClienteRequest;
import com.barberpro.dtos.ClienteResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.services.ClienteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public PaginaResponse<ClienteResponse> listar(@RequestParam(required = false) String buscar,
                                                  Pageable pageable) {
        return clienteService.listar(buscar, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public ClienteResponse obtener(@PathVariable Integer id) {
        return clienteService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(solicitud));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'BARBERO')")
    public ClienteResponse actualizar(@PathVariable Integer id,
                                      @Valid @RequestBody ClienteRequest solicitud) {
        return clienteService.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
