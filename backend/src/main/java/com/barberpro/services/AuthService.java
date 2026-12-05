package com.barberpro.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.AuthResponse;
import com.barberpro.dtos.LoginRequest;
import com.barberpro.dtos.RegistroRequest;
import com.barberpro.entities.Rol;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.CorreoYaRegistradoException;
import com.barberpro.repositories.RolRepository;
import com.barberpro.repositories.UsuarioRepository;
import com.barberpro.security.JwtService;

/**
 * Logica de negocio de autenticacion: registro y login.
 */
@Service
public class AuthService {

    private static final String ROL_CLIENTE = "CLIENTE";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       RolRepository rolRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** Registra un cliente nuevo. El rol publico siempre es CLIENTE. */
    @Transactional
    public AuthResponse registrar(RegistroRequest solicitud) {
        String correo = solicitud.correo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoYaRegistradoException(correo);
        }

        Rol rol = rolRepository.findByNombre(ROL_CLIENTE)
                .orElseThrow(() -> new IllegalStateException("El rol CLIENTE no existe"));

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(solicitud.nombreCompleto().trim());
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(solicitud.contrasena()));
        usuario.setTelefono(solicitud.telefono());
        usuario.setRol(rol);
        usuario.setActivo(Boolean.TRUE);

        usuarioRepository.save(usuario);

        String token = jwtService.generarToken(usuario.getCorreo(), rol.getNombre());
        return new AuthResponse(token, "Bearer", usuario.getCorreo(),
                usuario.getNombreCompleto(), rol.getNombre());
    }

    /** Valida las credenciales y devuelve un token. */
    public AuthResponse login(LoginRequest solicitud) {
        String correo = solicitud.correo().trim().toLowerCase();

        // Lanza BadCredentialsException si el usuario o la contrasena no coinciden.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correo, solicitud.contrasena()));

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String token = jwtService.generarToken(usuario.getCorreo(), usuario.getRol().getNombre());
        return new AuthResponse(token, "Bearer", usuario.getCorreo(),
                usuario.getNombreCompleto(), usuario.getRol().getNombre());
    }
}
