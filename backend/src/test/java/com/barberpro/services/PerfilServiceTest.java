package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.barberpro.dtos.CambioContrasenaRequest;
import com.barberpro.dtos.PerfilActualizadoResponse;
import com.barberpro.dtos.PerfilRequest;
import com.barberpro.entities.Rol;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.CorreoYaRegistradoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.UsuarioRepository;
import com.barberpro.security.JwtService;

/** Pruebas unitarias del PerfilService. */
@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AlmacenamientoService almacenamientoService;

    @InjectMocks
    private PerfilService perfilService;

    private Usuario usuario() {
        Rol rol = new Rol();
        rol.setNombre("CLIENTE");
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNombreCompleto("Ana Gomez");
        usuario.setCorreo("ana@test.com");
        usuario.setContrasena("hash-viejo");
        usuario.setRol(rol);
        return usuario;
    }

    @Test
    void cambiarContrasena_actualIncorrecta_lanzaExcepcion() {
        when(usuarioRepository.findByCorreo("ana@test.com")).thenReturn(Optional.of(usuario()));
        when(passwordEncoder.matches("mala", "hash-viejo")).thenReturn(false);

        assertThatThrownBy(() ->
                perfilService.cambiarContrasena("ana@test.com", new CambioContrasenaRequest("mala", "nueva123")))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("actual");
    }

    @Test
    void cambiarContrasena_correcta_guardaElNuevoHash() {
        Usuario usuario = usuario();
        when(usuarioRepository.findByCorreo("ana@test.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("actual", "hash-viejo")).thenReturn(true);
        when(passwordEncoder.encode("nueva123")).thenReturn("hash-nuevo");

        perfilService.cambiarContrasena("ana@test.com", new CambioContrasenaRequest("actual", "nueva123"));

        assertThat(usuario.getContrasena()).isEqualTo("hash-nuevo");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void actualizar_correoDuplicado_lanzaExcepcion() {
        when(usuarioRepository.findByCorreo("ana@test.com")).thenReturn(Optional.of(usuario()));
        when(usuarioRepository.existsByCorreo("ocupado@test.com")).thenReturn(true);

        PerfilRequest solicitud = new PerfilRequest("Ana Gomez", "ocupado@test.com", "300");

        assertThatThrownBy(() -> perfilService.actualizar("ana@test.com", solicitud))
                .isInstanceOf(CorreoYaRegistradoException.class);
    }

    @Test
    void actualizar_datosValidos_devuelveTokenNuevo() {
        Usuario usuario = usuario();
        when(usuarioRepository.findByCorreo("ana@test.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(clienteRepository.findByUsuarioId(1)).thenReturn(Optional.empty());
        when(jwtService.generarToken("ana@test.com", "CLIENTE")).thenReturn("token-nuevo");

        PerfilActualizadoResponse respuesta =
                perfilService.actualizar("ana@test.com", new PerfilRequest("Ana Editada", "ana@test.com", "300111"));

        assertThat(respuesta.token()).isEqualTo("token-nuevo");
        assertThat(respuesta.perfil().nombreCompleto()).isEqualTo("Ana Editada");
    }
}
