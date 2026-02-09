package com.distribuida.authors.rest;

import io.helidon.health.HealthCheck;
import io.helidon.health.HealthCheckResponse;

/**
 * Custom liveness check for the application.
 */
public class CustomLivenessCheck implements HealthCheck {

    @Override
    public HealthCheckResponse call() {
        // Lógica para verificar el estado de la aplicación
        boolean appStatus = true; // Por ejemplo, verificar si un servicio esencial está activo

        if (appStatus) {
            return HealthCheckResponse.builder()
                    .status(true)
                    .detail("message", "Servicio esencial activo")
                    .build();
        } else {
            return HealthCheckResponse.builder()
                    .status(false)
                    .detail("message", "Servicio esencial inactivo")
                    .build();
        }
    }
}
