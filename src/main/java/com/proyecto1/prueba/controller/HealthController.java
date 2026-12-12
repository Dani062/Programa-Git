package com.proyecto1.prueba.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicio de verificación de estado. Lo usa el servidor en la nube para
 * comprobar que la API está viva, y sirve para "despertar" el servicio.
 * URL: GET /health
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("estado", "ok", "servicio", "SISE Pro API");
    }
}
