package com.barberpro.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro de rate limiting para el endpoint de login.
 * Limita a 10 peticiones por minuto por dirección IP para prevenir
 * ataques de fuerza bruta contra las credenciales de usuario.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS = 10;
    private static final long WINDOW_SECONDS = 60;
    private static final int MAX_ENTRIES = 10_000;
    private static final String LOGIN_PATH = "/api/auth/login";

    @Value("${security.rate-limit.trust-proxy:false}")
    private boolean trustProxy;

    private final Map<String, RateLimitEntry> entries = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();
        if (!LOGIN_PATH.equals(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String ip = obtenerIpCliente(request);

        // Limpieza oportunista: eliminar entradas expiradas cuando el mapa crece demasiado
        if (entries.size() > MAX_ENTRIES) {
            entries.entrySet().removeIf(entry -> {
                Instant we = entry.getValue().windowEnd();
                return we != null && we.isBefore(Instant.now());
            });
        }

        RateLimitEntry entry = entries.computeIfAbsent(ip, k -> new RateLimitEntry());
        Instant now = Instant.now();

        // Reiniciar ventana si expiró
        synchronized (entry) {
            if (now.isAfter(entry.windowEnd())) {
                entry.reset(now);
            }

            if (entry.count() >= MAX_REQUESTS) {
                response.setStatus(429);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(
                        "{\"mensaje\":\"Demasiadas peticiones de inicio de sesión. Intente de nuevo más tarde.\"}"
                );
                return;
            }

            entry.increment();
        }

        filterChain.doFilter(request, response);
    }

    private String obtenerIpCliente(HttpServletRequest request) {
        if (trustProxy) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                // X-Forwarded-For puede contener múltiples IPs separadas por comas;
                // la primera es la del cliente original.
                String primera = xff.split(",")[0].trim();
                if (!primera.isBlank()) {
                    return primera;
                }
            }
        }
        return request.getRemoteAddr();
    }

    private static class RateLimitEntry {
        private int count = 0;
        private Instant windowEnd;

        RateLimitEntry() {
            this.windowEnd = Instant.now().plusSeconds(WINDOW_SECONDS);
        }

        synchronized Instant windowEnd() {
            return windowEnd;
        }

        synchronized int count() {
            return count;
        }

        synchronized void increment() {
            this.count++;
        }

        synchronized void reset(Instant now) {
            this.count = 1;
            this.windowEnd = now.plusSeconds(WINDOW_SECONDS);
        }
    }
}
