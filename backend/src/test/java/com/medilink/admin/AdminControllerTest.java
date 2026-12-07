package com.medilink.admin;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import com.medilink.tenant.TenantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
class AdminControllerTest extends PruebaWeb {

    @MockBean PlanRepository planRepository;
    @MockBean SuscripcionRepository suscripcionRepository;
    @MockBean TenantRepository tenantRepository;

    @Test
    void adminClinica_noVeMetricas_403() throws Exception {
        mvc.perform(get("/admin/metrics").header("Authorization", token(Role.ADMIN_CLINICA))).andExpect(status().isForbidden());
    }

    @Test
    void adminClinica_puedeVerPlanes_200() throws Exception {
        when(planRepository.findAll()).thenReturn(List.of());
        mvc.perform(get("/admin/plans").header("Authorization", token(Role.ADMIN_CLINICA))).andExpect(status().isOk());
    }

    @Test
    void medico_noVePlanes_403() throws Exception {
        mvc.perform(get("/admin/plans").header("Authorization", token(Role.MEDICO))).andExpect(status().isForbidden());
    }

    @Test
    void adminClinica_noCreaPlanes_403() throws Exception {
        mvc.perform(post("/admin/plans").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Pro\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearPlan_sinNombre_400() throws Exception {
        mvc.perform(post("/admin/plans").header("Authorization", token(Role.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"maxMedicos\":5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void suscripcion_sinPlan_400() throws Exception {
        mvc.perform(post("/admin/subscription").header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ACTIVA\"}"))
                .andExpect(status().isBadRequest());
    }
}
