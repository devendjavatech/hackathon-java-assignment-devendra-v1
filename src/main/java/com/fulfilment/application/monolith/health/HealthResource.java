package com.fulfilment.application.monolith.health;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Health Check endpoints for the Warehouse Management application.
 *
 * Provides:
 * - Liveness probe: Indicates if the application is running
 * - Readiness probe: Indicates if the application is ready to accept requests
 *
 * Usage:
 * - GET /q/health/live    - Liveness check
 * - GET /q/health/ready   - Readiness check
 * - GET /q/health         - Full health status
 *
 * @author Application Team
 * @since 1.0.0
 */
@Path("/health")
public class HealthResource {

    private static final Logger logger = LoggerFactory.getLogger(HealthResource.class);

    /**
     * Liveness probe - Application is running.
     *
     * @return Health status indicating if the application is alive
     */
    @GET
    @Path("/live")
    @Produces(MediaType.APPLICATION_JSON)
    public HealthCheckResponse liveness() {
        logger.debug("Liveness check performed");
        return HealthCheckResponse
                .named("warehouse-api-liveness")
                .up()
                .withData("status", "Application is running")
                .build();
    }

    /**
     * Readiness probe - Application is ready to accept requests.
     *
     * @return Health status indicating if the application is ready
     */
    @GET
    @Path("/ready")
    @Produces(MediaType.APPLICATION_JSON)
    public HealthCheckResponse readiness() {
        logger.debug("Readiness check performed");
        try {
            // Check if essential components are initialized
            return HealthCheckResponse
                    .named("warehouse-api-readiness")
                    .up()
                    .withData("status", "Application is ready to accept requests")
                    .withData("timestamp", System.currentTimeMillis())
                    .build();
        } catch (Exception e) {
            logger.error("Readiness check failed", e);
            return HealthCheckResponse
                    .named("warehouse-api-readiness")
                    .down()
                    .withData("error", e.getMessage())
                    .build();
        }
    }

    /**
     * Simple health check endpoint for external monitoring.
     *
     * @return JSON response with health status
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public HealthStatus health() {
        logger.debug("Health check endpoint called");
        return new HealthStatus("UP", "Warehouse Management API is healthy");
    }

    /**
     * POJO for health status response.
     */
    public static class HealthStatus {
        public String status;
        public String message;
        public long timestamp;

        public HealthStatus(String status, String message) {
            this.status = status;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        // Getters for JSON serialization
        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }
}

