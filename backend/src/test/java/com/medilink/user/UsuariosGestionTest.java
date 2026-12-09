package com.medilink.user;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import com.medilink.tenant.TenantRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UsuariosGestionTest extends PruebaWeb {
    @MockBean TenantRepository tenants;
    @Autowired PasswordEncoder encoder;

    private static final String NUEVO = "{\"nombre\":\"Ana\",\"correo\":\"ana@clinica.mx\",\"password\":\"Segura123!\",\"rol\":\"MEDICO\",\"tenantId\":\"%s\"}";

    private User usuario(UUID tenant) {
        User u = User.builder().id(UUID.randomUUID()).tenantId(tenant).nombre("Luis").correo("luis@clinica.mx")
                .passwordHash("viejo").rol(Role.MEDICO).activo(true).build();
        when(userRepository.findById(u.getId())).thenReturn(Optional.of(u));
        return u;
    }

    @Test
    void superAdmin_creaUsuarioEnOtraClinica() throws Exception {
        when(tenants.existsById(TENANT_B)).thenReturn(true);
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/users").header("Authorization", token(Role.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted(TENANT_B)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value(TENANT_B.toString()));
    }

    @Test
    void superAdmin_clinicaInexistente_400() throws Exception {
        when(tenants.existsById(TENANT_B)).thenReturn(false);
        mvc.perform(post("/users").header("Authorization", token(Role.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted(TENANT_B)))
                .andExpect(status().isBadRequest());
        verify(userRepository, never()).save(any());
    }

    @Test
    void adminClinica_ignoraTenantDelBody() throws Exception {
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/users").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted(TENANT_B)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value(TENANT_A.toString()));
    }

    @Test
    void adminClinica_cambiaPasswordDeSuClinica() throws Exception {
        User u = usuario(TENANT_A);
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/users/" + u.getId()).header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"NuevaClave2026!\"}"))
                .andExpect(status().isOk());
        ArgumentCaptor<User> guardado = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(guardado.capture());
        assertThat(encoder.matches("NuevaClave2026!", guardado.getValue().getPasswordHash())).isTrue();
        assertThat(guardado.getValue().getFailedAttempts()).isZero();
    }

    @Test
    void cambiarPassword_muyCorta_400() throws Exception {
        User u = usuario(TENANT_A);
        mvc.perform(put("/users/" + u.getId()).header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.password").exists());
        verify(userRepository, never()).save(any());
    }

    @Test
    void nadieSeDesactivaASiMismo_400() throws Exception {
        User yo = User.builder().id(USUARIO).tenantId(TENANT_A).nombre("Yo").correo("yo@clinica.mx")
                .rol(Role.ADMIN_CLINICA).activo(true).build();
        when(userRepository.findById(USUARIO)).thenReturn(Optional.of(yo));
        mvc.perform(delete("/users/" + USUARIO).header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isBadRequest());
        verify(userRepository, never()).save(any());
    }
}
