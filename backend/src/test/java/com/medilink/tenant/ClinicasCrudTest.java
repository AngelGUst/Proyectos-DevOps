package com.medilink.tenant;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TenantController.class)
class ClinicasCrudTest extends PruebaWeb {
    @MockBean TenantRepository tenants;
    @MockBean SucursalRepository sucursales;

    private static final UUID PLATAFORMA = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private Tenant clinica(UUID id) {
        Tenant t = Tenant.builder().id(id).nombre("Clínica").estado("ACTIVO").build();
        when(tenants.findById(id)).thenReturn(Optional.of(t));
        return t;
    }

    @Test
    void superAdmin_suspendeClinica_204() throws Exception {
        Tenant t = clinica(TENANT_B);
        mvc.perform(delete("/tenants/" + TENANT_B).header("Authorization", token(Role.SUPER_ADMIN)))
                .andExpect(status().isNoContent());
        assertThat(t.getEstado()).isEqualTo("SUSPENDIDO");
        verify(tenants).save(t);
    }

    @Test
    void noSeSuspendeLaPlataforma_400() throws Exception {
        clinica(PLATAFORMA);
        mvc.perform(delete("/tenants/" + PLATAFORMA).header("Authorization", token(Role.SUPER_ADMIN)))
                .andExpect(status().isBadRequest());
        verify(tenants, never()).save(any());
    }

    @Test
    void adminClinica_noSuspendeClinicas_403() throws Exception {
        clinica(TENANT_A);
        mvc.perform(delete("/tenants/" + TENANT_A).header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void editarClinica_actualizaRfc() throws Exception {
        Tenant t = clinica(TENANT_B);
        when(tenants.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/tenants/" + TENANT_B).header("Authorization", token(Role.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nueva\",\"rfc\":\"NUE010101AB1\",\"plan\":\"PROFESIONAL\",\"estado\":\"ACTIVO\"}"))
                .andExpect(status().isOk());
        assertThat(t.getRfc()).isEqualTo("NUE010101AB1");
        assertThat(t.getNombre()).isEqualTo("Nueva");
    }

    @Test
    void adminClinica_editaYBorraSucursalPropia() throws Exception {
        Sucursal s = Sucursal.builder().id(UUID.randomUUID()).tenantId(TENANT_A).nombre("Centro").build();
        when(sucursales.findById(s.getId())).thenReturn(Optional.of(s));
        when(sucursales.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/tenants/" + TENANT_A + "/sucursales/" + s.getId()).header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Norte\",\"direccion\":\"Av. 1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Norte"));
        mvc.perform(delete("/tenants/" + TENANT_A + "/sucursales/" + s.getId()).header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isNoContent());
        verify(sucursales).delete(s);
    }

    @Test
    void adminClinica_noBorraSucursalDeOtraClinica_403() throws Exception {
        Sucursal s = Sucursal.builder().id(UUID.randomUUID()).tenantId(TENANT_B).nombre("Centro").build();
        when(sucursales.findById(s.getId())).thenReturn(Optional.of(s));
        // aunque la URL diga su propia clínica, la sucursal es de otra
        mvc.perform(delete("/tenants/" + TENANT_A + "/sucursales/" + s.getId()).header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isNotFound());
        verify(sucursales, never()).delete(any());
    }
}
