package com.barberpro.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de seguridad de integración: verifica que los endpoints protegidos
 * requieren autenticación y que los roles restringidos no pueden acceder a
 * recursos de administrador.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/api/usuarios/yo"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeEliminarPago_devuelve403() throws Exception {
        UserDetails cliente = User.builder()
                .username("cliente@test.com")
                .password("password")
                .roles("CLIENTE")
                .build();

        mockMvc.perform(delete("/api/pagos/1")
                .with(user(cliente)))
                .andExpect(status().isForbidden());
    }
}
