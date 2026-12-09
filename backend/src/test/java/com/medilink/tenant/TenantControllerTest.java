package com.medilink.tenant;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TenantController.class)
class TenantControllerTest extends PruebaWeb {

    @MockBean TenantRepository tenantRepository;
    @MockBean SucursalRepository sucursalRepository;

    @Test
    void adminClinica_noPuedeListarClinicas_403() throws Exception {
        mvc.perform(get("/tenants").header("Authorization", token(Role.ADMIN_CLINICA))).andExpect(status().isForbidden());
    }

    @Test
    void superAdmin_listaClinicas_200() throws Exception {
        when(tenantRepository.findAll()).thenReturn(List.of());
        mvc.perform(get("/tenants").header("Authorization", token(Role.SUPER_ADMIN))).andExpect(status().isOk());
    }

    @Test
    void adminClinica_veSoloSusSucursales() throws Exception {
        mvc.perform(get("/tenants/" + TENANT_B + "/sucursales").header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isForbidden());
        when(sucursalRepository.findByTenantId(TENANT_A)).thenReturn(List.of());
        mvc.perform(get("/tenants/" + TENANT_A + "/sucursales").header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isOk());
    }

    @Test
    void crearClinica_sinNombre_400() throws Exception {
        mvc.perform(post("/tenants").header("Authorization", token(Role.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"plan\":\"BASICO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombre").exists());
        verify(tenantRepository, never()).save(any());
    }

    @Test
    void crearSucursal_sinNombre_400() throws Exception {
        mvc.perform(post("/tenants/" + TENANT_A + "/sucursales").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"direccion\":\"Centro\"}"))
                .andExpect(status().isBadRequest());
    }
}
