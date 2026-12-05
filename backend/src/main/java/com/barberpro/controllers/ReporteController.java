package com.barberpro.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.barberpro.dtos.IngresosResponse;
import com.barberpro.dtos.ResumenResponse;
import com.barberpro.dtos.ServicioPopularResponse;
import com.barberpro.services.ReporteService;

@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    public ResumenResponse resumen() {
        return reporteService.resumen();
    }

    @GetMapping("/servicios-populares")
    public List<ServicioPopularResponse> serviciosPopulares() {
        return reporteService.serviciosPopulares();
    }

    @GetMapping("/ingresos")
    public IngresosResponse ingresos(@RequestParam(required = false) LocalDate desde,
                                     @RequestParam(required = false) LocalDate hasta) {
        return reporteService.ingresos(desde, hasta);
    }
}
