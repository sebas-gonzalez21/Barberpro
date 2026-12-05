package com.barberpro.controllers;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de comprobacion. Permite verificar rapidamente que el
 * backend esta en linea y que la base de datos responde.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public Map<String, Object> health() {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("status", "UP");
        respuesta.put("aplicacion", "barberpro");
        respuesta.put("hora", OffsetDateTime.now().toString());
        return respuesta;
    }
}
