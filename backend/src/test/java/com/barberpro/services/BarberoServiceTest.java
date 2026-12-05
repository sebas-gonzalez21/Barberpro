package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.barberpro.dtos.BarberoRequest;
import com.barberpro.dtos.BarberoResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Rol;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.CorreoYaRegistradoException;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.mappers.BarberoMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.RolRepository;
import com.barberpro.repositories.ServicioRepository;
import com.barberpro.repositories.UsuarioRepository;

/** Pruebas unitarias del BarberoService (sin Spring ni base de datos). */
@ExtendWith(MockitoExtension.class)
class BarberoServiceTest {

    @Mock
    private BarberoRepository barberoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private ServicioRepository servicioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private BarberoMapper barberoMapper;

    @InjectMocks
    private BarberoService barberoService;

    @Test
    void crear_hasheaLaContrasenaYGuardaElBarbero() {
        BarberoRequest solicitud =
                new BarberoRequest("Luis Mora", "luis@test.com", "clave123", "3001234567", "Fade", null, true, null);

        when(usuarioRepository.existsByCorreo("luis@test.com")).thenReturn(false);
        Rol rol = new Rol();
        rol.setNombre("BARBERO");
        when(rolRepository.findByNombre("BARBERO")).thenReturn(Optional.of(rol));
        when(passwordEncoder.encode("clave123")).thenReturn("hash-bcrypt");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(barberoRepository.save(any(Barbero.class))).thenAnswer(inv -> inv.getArgument(0));
        when(barberoMapper.aRespuesta(any(Barbero.class)))
                .thenReturn(new BarberoResponse(1, 1, "Luis Mora", "luis@test.com", "3001234567",
                        "Fade", null, true, List.of()));

        BarberoResponse resultado = barberoService.crear(solicitud);

        assertThat(resultado.id()).isEqualTo(1);
        assertThat(resultado.nombreCompleto()).isEqualTo("Luis Mora");
        verify(passwordEncoder).encode("clave123");
        verify(barberoRepository).save(any(Barbero.class));
    }

    @Test
    void crear_correoDuplicado_lanzaExcepcion() {
        when(usuarioRepository.existsByCorreo("repetido@test.com")).thenReturn(true);

        BarberoRequest solicitud =
                new BarberoRequest("X", "repetido@test.com", "clave123", null, null, null, null, null);

        assertThatThrownBy(() -> barberoService.crear(solicitud))
                .isInstanceOf(CorreoYaRegistradoException.class);
    }

    @Test
    void obtener_inexistente_lanzaExcepcion() {
        when(barberoRepository.findById(9)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> barberoService.obtener(9))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void eliminar_desactivaBarberoYUsuario() {
        Barbero barbero = new Barbero();
        barbero.setActivo(true);
        Usuario usuario = new Usuario();
        usuario.setActivo(true);
        barbero.setUsuario(usuario);

        when(barberoRepository.findById(3)).thenReturn(Optional.of(barbero));

        barberoService.eliminar(3);

        assertThat(barbero.getActivo()).isFalse();
        assertThat(usuario.getActivo()).isFalse();
        verify(barberoRepository).save(barbero);
    }
}
