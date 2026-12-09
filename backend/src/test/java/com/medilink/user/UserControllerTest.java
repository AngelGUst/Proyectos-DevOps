package com.medilink.user;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest extends PruebaWeb {
    @org.springframework.boot.test.mock.mockito.MockBean com.medilink.tenant.TenantRepository tenantRepository;

    private static final String NUEVO = "{\"nombre\":\"Ana\",\"correo\":\"ana@clinica.mx\",\"password\":\"Segura123!\",\"rol\":\"%s\"}";

    @Test
    void medico_noPuedeListarUsuarios_403() throws Exception {
        mvc.perform(get("/users").header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("No tienes permiso para esta acción"));
    }

    @Test
    void adminClinica_listaSoloSuClinica() throws Exception {
        when(userRepository.findByTenantId(TENANT_A)).thenReturn(List.of());
        mvc.perform(get("/users").header("Authorization", token(Role.ADMIN_CLINICA))).andExpect(status().isOk());
        verify(userRepository).findByTenantId(TENANT_A);
        verify(userRepository, never()).findAll();
    }

    @Test
    void superAdmin_listaTodos() throws Exception {
        when(userRepository.findAll()).thenReturn(List.of());
        mvc.perform(get("/users").header("Authorization", token(Role.SUPER_ADMIN))).andExpect(status().isOk());
        verify(userRepository).findAll();
    }

    @Test
    void adminClinica_noPuedeCrearSuperAdmin_403() throws Exception {
        mvc.perform(post("/users").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("SUPER_ADMIN")))
                .andExpect(status().isForbidden());
        verify(userRepository, never()).save(any());
    }

    @Test
    void adminClinica_creaUsuarioEnSuClinica_200() throws Exception {
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/users").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("ENFERMERIA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value(TENANT_A.toString()))
                .andExpect(jsonPath("$.rol").value("ENFERMERIA"));
    }

    @Test
    void adminClinica_noPuedeEditarUsuarioDeOtraClinica_403() throws Exception {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(
                User.builder().id(id).tenantId(TENANT_B).nombre("Luis").correo("luis@otra.mx").rol(Role.MEDICO).build()));
        mvc.perform(put("/users/" + id).header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Cambiado\"}"))
                .andExpect(status().isForbidden());
        verify(userRepository, never()).save(any());
    }

    @Test
    void adminClinica_noPuedeAscenderASuperAdmin_403() throws Exception {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(
                User.builder().id(id).tenantId(TENANT_A).nombre("Luis").correo("luis@clinica.mx").rol(Role.MEDICO).build()));
        mvc.perform(put("/users/" + id).header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"SUPER_ADMIN\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearUsuario_correoInvalido_400() throws Exception {
        mvc.perform(post("/users").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"correo\":\"ana\",\"password\":\"Segura123!\",\"rol\":\"MEDICO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.correo").exists());
    }

    @Test
    void crearUsuario_rolInexistente_400() throws Exception {
        mvc.perform(post("/users").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("JEFE")))
                .andExpect(status().isBadRequest());
    }
}
