package com.barberpro.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.PrintWriter;
import java.io.StringWriter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private FilterChain filterChain;

    private RateLimitFilter filter;
    private StringWriter responseWriter;

    @BeforeEach
    void setUp() {
        filter = new RateLimitFilter();
        responseWriter = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    @Test
    void mismasIP_sobrepasanLimite_devuelve429() throws Exception {
        when(request.getServletPath()).thenReturn("/api/auth/login");
        when(request.getRemoteAddr()).thenReturn("192.168.1.1");

        // Las primeras 10 peticiones pasan al filterChain
        for (int i = 0; i < 10; i++) {
            filter.doFilterInternal(request, response, filterChain);
        }
        verify(filterChain, times(10)).doFilter(request, response);

        // La 11ª petición debe ser rechazada sin pasar al filterChain
        filter.doFilterInternal(request, response, filterChain);
        verify(filterChain, times(10)).doFilter(request, response);

        // El cuerpo de la respuesta debe contener el mensaje de error
        assertThat(responseWriter.toString()).contains("Demasiadas peticiones");
    }

    @Test
    void otrasRutas_noSeLimitan() throws Exception {
        when(request.getServletPath()).thenReturn("/api/clientes");
        when(request.getRemoteAddr()).thenReturn("192.168.1.1");

        // Más de 10 peticiones a otra ruta no deben ser limitadas
        for (int i = 0; i < 15; i++) {
            filter.doFilterInternal(request, response, filterChain);
        }
        verify(filterChain, times(15)).doFilter(request, response);
    }

    @Test
    void distintasIPs_noSeAfectanMutuamente() throws Exception {
        when(request.getServletPath()).thenReturn("/api/auth/login");

        // IP 1 hace 10 peticiones
        when(request.getRemoteAddr()).thenReturn("192.168.1.1");
        for (int i = 0; i < 10; i++) {
            filter.doFilterInternal(request, response, filterChain);
        }

        // IP 2 hace 10 peticiones (debe pasar porque es IP distinta)
        when(request.getRemoteAddr()).thenReturn("192.168.1.2");
        for (int i = 0; i < 10; i++) {
            filter.doFilterInternal(request, response, filterChain);
        }

        verify(filterChain, times(20)).doFilter(request, response);
    }
}
