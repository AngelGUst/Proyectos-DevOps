package com.medilink.admin;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import com.medilink.tenant.TenantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
class PlanesCrudTest extends PruebaWeb {
    @MockBean PlanRepository plans;
    @MockBean SuscripcionRepository subs;
    @MockBean TenantRepository tenants;

    private static final String PLAN = "{\"nombre\":\"Premium\",\"maxMedicos\":20,\"modulos\":\"ECE\",\"precioMensual\":7999}";

    private Plan plan() {
        Plan p = Plan.builder().id(UUID.randomUUID()).nombre("Básico").maxMedicos(1).precioMensual(999.0).build();
        when(plans.findById(p.getId())).thenReturn(Optional.of(p));
        return p;
    }

    @Test
    void superAdmin_editaPlan_200() throws Exception {
        Plan p = plan();
        when(plans.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(put("/admin/plans/" + p.getId()).header("Authorization", token(Role.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(PLAN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Premium"))
                .andExpect(jsonPath("$.maxMedicos").value(20));
    }

    @Test
    void adminClinica_noEditaPlan_403() throws Exception {
        Plan p = plan();
        mvc.perform(put("/admin/plans/" + p.getId()).header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content(PLAN))
                .andExpect(status().isForbidden());
        verify(plans, never()).save(any());
    }

    @Test
    void editarPlan_precioNegativo_400() throws Exception {
        Plan p = plan();
        mvc.perform(put("/admin/plans/" + p.getId()).header("Authorization", token(Role.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"X\",\"maxMedicos\":1,\"precioMensual\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.precioMensual").exists());
    }

    @Test
    void superAdmin_borraPlanSinUso_204() throws Exception {
        Plan p = plan();
        when(subs.existsByPlanId(p.getId())).thenReturn(false);
        mvc.perform(delete("/admin/plans/" + p.getId()).header("Authorization", token(Role.SUPER_ADMIN)))
                .andExpect(status().isNoContent());
        verify(plans).delete(p);
    }

    @Test
    void borrarPlanEnUso_409() throws Exception {
        Plan p = plan();
        when(subs.existsByPlanId(p.getId())).thenReturn(true);
        mvc.perform(delete("/admin/plans/" + p.getId()).header("Authorization", token(Role.SUPER_ADMIN)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
        verify(plans, never()).delete(any());
    }
}
