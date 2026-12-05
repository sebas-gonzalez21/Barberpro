package com.barberpro.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.barberpro.dtos.CambioContrasenaRequest;
import com.barberpro.dtos.PerfilActualizadoResponse;
import com.barberpro.dtos.PerfilRequest;
import com.barberpro.dtos.PerfilResponse;
import com.barberpro.entities.Cliente;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.CorreoYaRegistradoException;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.UsuarioRepository;
import com.barberpro.security.JwtService;

/**
 * Logica del perfil propio: ver y editar datos, cambiar contrasena y
 * actualizar la foto. Disponible para todos los roles.
 */
@Service
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AlmacenamientoService almacenamientoService;

    public PerfilService(UsuarioRepository usuarioRepository,
                         ClienteRepository clienteRepository,
                         PasswordEncoder passwordEncoder,
                         JwtService jwtService,
                         AlmacenamientoService almacenamientoService) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.almacenamientoService = almacenamientoService;
    }

    @Transactional(readOnly = true)
    public PerfilResponse obtener(String correoUsuario) {
        return aRespuesta(usuarioActual(correoUsuario));
    }

    @Transactional
    public PerfilActualizadoResponse actualizar(String correoUsuario, PerfilRequest solicitud) {
        Usuario usuario = usuarioActual(correoUsuario);
        String nuevoCorreo = solicitud.correo().trim().toLowerCase();

        if (!nuevoCorreo.equalsIgnoreCase(usuario.getCorreo())
                && usuarioRepository.existsByCorreo(nuevoCorreo)) {
            throw new CorreoYaRegistradoException(nuevoCorreo);
        }

        usuario.setNombreCompleto(solicitud.nombreCompleto().trim());
        usuario.setTelefono(limpiar(solicitud.telefono()));
        usuario.setCorreo(nuevoCorreo);
        usuarioRepository.save(usuario);

        // Si el usuario tiene ficha de cliente, se mantiene sincronizada.
        clienteRepository.findByUsuarioId(usuario.getId()).ifPresent(cliente -> {
            cliente.setNombreCompleto(usuario.getNombreCompleto());
            cliente.setTelefono(usuario.getTelefono());
            cliente.setCorreo(usuario.getCorreo());
            clienteRepository.save(cliente);
        });

        String token = jwtService.generarToken(usuario.getCorreo(), usuario.getRol().getNombre());
        return new PerfilActualizadoResponse(token, aRespuesta(usuario));
    }

    @Transactional
    public void cambiarContrasena(String correoUsuario, CambioContrasenaRequest solicitud) {
        Usuario usuario = usuarioActual(correoUsuario);

        if (!passwordEncoder.matches(solicitud.contrasenaActual(), usuario.getContrasena())) {
            throw new SolicitudInvalidaException("La contrasena actual es incorrecta");
        }
        usuario.setContrasena(passwordEncoder.encode(solicitud.contrasenaNueva()));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public PerfilResponse actualizarFoto(String correoUsuario, MultipartFile archivo) {
        Usuario usuario = usuarioActual(correoUsuario);
        String fotoAnterior = usuario.getFotoPerfil();

        String url = almacenamientoService.guardarFoto(archivo);
        usuario.setFotoPerfil(url);
        usuarioRepository.save(usuario);

        almacenamientoService.eliminarFoto(fotoAnterior);
        return aRespuesta(usuario);
    }

    private Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
    }

    private PerfilResponse aRespuesta(Usuario usuario) {
        return new PerfilResponse(
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getRol().getNombre(),
                usuario.getFotoPerfil(),
                usuario.getFechaRegistro());
    }

    private String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
