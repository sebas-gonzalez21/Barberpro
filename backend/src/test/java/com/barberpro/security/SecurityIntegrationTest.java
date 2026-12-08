package com.barberpro.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Pruebas de seguridad de integración: verifica que los endpoints protegidos
 * requieren autenticación y que los roles restringidos no pueden acceder a
 * recursos de administrador.
 */
@SpringBootTest
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Se aplica la cadena de filtros de Spring Security al MockMvc.
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private UserDetails usuarioConRol(String rol) {
        return User.builder()
                .username(rol.toLowerCase() + "@test.com")
                .password("password")
                .roles(rol)
                .build();
    }

    @Test
    void sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/api/usuarios/yo"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeAnularPago_devuelve403() throws Exception {
        mockMvc.perform(patch("/api/pagos/1/anular")
                        .with(user(usuarioConRol("CLIENTE"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeListarPagos_devuelve403() throws Exception {
        mockMvc.perform(get("/api/pagos")
                        .with(user(usuarioConRol("CLIENTE"))))
                .andExpect(status().isForbidden());
    }
}