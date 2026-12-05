package com.barberpro.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.barberpro.dtos.AuthResponse;
import com.barberpro.dtos.LoginRequest;
import com.barberpro.dtos.RegistroRequest;
import com.barberpro.services.AuthService;

import jakarta.validation.Valid;

import java.time.Duration;

/**
 * Controlador de autenticación: registro, login y cierre de sesión.
 * <p>
 * Las contraseñas se validan y hashean con BCrypt en el servicio.
 * Los tokens JWT se envían al cliente como cookie HttpOnly, segura y
 * con SameSite=Strict para proteger contra ataques XSS y CSRF.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Value("${security.cookie.secure:false}")
    private boolean secureCookie;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @PreAuthorize("permitAll")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest solicitud) {
        AuthResponse auth = authService.registrar(solicitud);
        ResponseCookie cookie = construirCookieToken(auth.token());
        return ResponseEntity.status(HttpStatus.CREATED)
                .headers(h -> h.add(HttpHeaders.SET_COOKIE, cookie.toString()))
                .body(auth);
    }

    @PostMapping("/login")
    @PreAuthorize("permitAll")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest solicitud) {
        AuthResponse auth = authService.login(solicitud);
        ResponseCookie cookie = construirCookieToken(auth.token());
        return ResponseEntity.ok(auth)
                .headers(h -> h.add(HttpHeaders.SET_COOKIE, cookie.toString()))
                .build();
    }

    @PostMapping("/logout")
    @PreAuthorize("permitAll")
    public ResponseEntity<Void> logout() {
        ResponseCookie cookie = ResponseCookie.from("barberpro_token", "")
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(Duration.ZERO)
                .sameSite("Strict")
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    /**
     * Construye una cookie HttpOnly con el token JWT.
     * <p>
     * La cookie se configura con:
     * <ul>
     *   <li>{@code HttpOnly}: no accesible desde JavaScript (protege contra XSS)</li>
     *   <li>{@code Secure}: solo se envía por HTTPS (requiere configuración en producción)</li>
     *   <li>{@code SameSite=Strict}: solo se envía en peticiones del mismo sitio (protege contra CSRF)</li>
     *   <li>{@code Path=/}: disponible en toda la aplicación</li>
     *   <li>{@code Max-Age=2h}: expira en 2 horas</li>
     * </ul>
     *
     * @param token el JWT a empaquetar en la cookie
     * @return la cookie configurada
     */
    private ResponseCookie construirCookieToken(String token) {
        return ResponseCookie.from("barberpro_token", token)
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(Duration.ofHours(2))
                .sameSite("Strict")
                .build();
    }
}
