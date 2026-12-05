package com.barberpro.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Servicio encargado de crear y validar los tokens JWT.
 *
 * Un JWT tiene tres partes: cabecera, cuerpo (claims) y firma.
 * La firma garantiza que el token no fue alterado.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long milisegundosExpiracion;

    public JwtService(@Value("${security.jwt.secret}") String secreto,
                      @Value("${security.jwt.expiration-minutes}") long minutosExpiracion) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.milisegundosExpiracion = minutosExpiracion * 60_000L;
    }

    /** Crea un token con el correo como sujeto y el rol como dato adicional. */
    public String generarToken(String correo, String rol) {
        Date ahora = new Date();
        Date expira = new Date(ahora.getTime() + milisegundosExpiracion);

        return Jwts.builder()
                .subject(correo)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(expira)
                .signWith(clave)
                .compact();
    }

    public String extraerCorreo(String token) {
        return parsear(token).getSubject();
    }

    public String extraerRol(String token) {
        return parsear(token).get("rol", String.class);
    }

    /** Comprueba que el token corresponde al usuario y no ha expirado. */
    public boolean esValido(String token, String correo) {
        Claims claims = parsear(token);
        return claims.getSubject().equals(correo)
                && claims.getExpiration().after(new Date());
    }

    private Claims parsear(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
