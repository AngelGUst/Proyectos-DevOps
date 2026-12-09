package com.medilink.auth;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import com.medilink.tenant.Tenant;
import com.medilink.tenant.TenantRepository;
import com.medilink.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class LoginClinicasTest extends PruebaWeb {
    @MockBean TenantRepository tenants;
    @Autowired PasswordEncoder encoder;

    private static final String LOGIN = "{\"email\":\"ana@clinica.mx\",\"password\":\"Segura123!\"}";

    private User usuario(UUID tenant) {
        return User.builder().id(UUID.randomUUID()).tenantId(tenant).nombre("Ana").correo("ana@clinica.mx")
                .passwordHash(encoder.encode("Segura123!")).rol(Role.MEDICO).activo(true).build();
    }

    private void clinica(UUID id, String nombre, String estado) {
        when(tenants.findById(id)).thenReturn(Optional.of(Tenant.builder().id(id).nombre(nombre).estado(estado).build()));
    }

    @Test
    void correoEnUnaSolaClinica_entraSinTenant_200() throws Exception {
        when(userRepository.findAllByCorreo("ana@clinica.mx")).thenReturn(List.of(usuario(TENANT_A)));
        clinica(TENANT_A, "Clínica A", "ACTIVO");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void correoEnVariasClinicas_pideElegirPorNombre_409() throws Exception {
        when(userRepository.findAllByCorreo("ana@clinica.mx")).thenReturn(List.of(usuario(TENANT_A), usuario(TENANT_B)));
        clinica(TENANT_A, "Clínica A", "ACTIVO");
        clinica(TENANT_B, "Clínica B", "ACTIVO");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.clinicas.length()").value(2))
                .andExpect(jsonPath("$.clinicas[0].nombre").exists())
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void correoEnVariasClinicas_passwordIncorrecta_401_sinRevelarClinicas() throws Exception {
        when(userRepository.findAllByCorreo("ana@clinica.mx")).thenReturn(List.of(usuario(TENANT_A), usuario(TENANT_B)));
        clinica(TENANT_A, "Clínica A", "ACTIVO");
        clinica(TENANT_B, "Clínica B", "ACTIVO");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@clinica.mx\",\"password\":\"otra\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.clinicas").doesNotExist());
    }

    @Test
    void clinicaSuspendida_noEntra_403() throws Exception {
        when(userRepository.findAllByCorreo("ana@clinica.mx")).thenReturn(List.of(usuario(TENANT_A)));
        clinica(TENANT_A, "Clínica A", "SUSPENDIDO");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void passwordIncorrecta_401() throws Exception {
        when(userRepository.findAllByCorreo("ana@clinica.mx")).thenReturn(List.of(usuario(TENANT_A)));
        clinica(TENANT_A, "Clínica A", "ACTIVO");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@clinica.mx\",\"password\":\"otra\"}"))
                .andExpect(status().isUnauthorized());
    }
}
