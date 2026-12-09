package com.medilink.security;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import com.medilink.user.User;
import com.medilink.user.UserController;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class SeguridadBaseTest extends PruebaWeb {
    @org.springframework.boot.test.mock.mockito.MockBean com.medilink.tenant.TenantRepository tenantRepository;

    @Test
    void sinToken_responde401() throws Exception {
        mvc.perform(get("/users")).andExpect(status().isUnauthorized());
    }

    @Test
    void listaDeUsuarios_noExponeSecretos() throws Exception {
        User u = User.builder().tenantId(TENANT_A).nombre("Ana").correo("ana@clinica.mx")
                .passwordHash("x").twoFaSecret("y").rol(Role.MEDICO).build();
        when(userRepository.findAll()).thenReturn(List.of(u));
        when(userRepository.findByTenantId(TENANT_A)).thenReturn(List.of(u));
        mvc.perform(get("/users").header("Authorization", token(Role.SUPER_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correo").value("ana@clinica.mx"))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist())
                .andExpect(jsonPath("$[0].twoFaSecret").doesNotExist());
    }

    @Test
    void cors_rechazaOrigenAjeno() throws Exception {
        mvc.perform(options("/users").header("Origin", "https://malo.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cors_aceptaOrigenConfigurado() throws Exception {
        mvc.perform(options("/users").header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }
}
