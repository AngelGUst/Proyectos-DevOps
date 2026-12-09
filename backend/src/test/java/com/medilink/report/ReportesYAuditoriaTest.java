package com.medilink.report;

import com.medilink.PruebaWeb;
import com.medilink.audit.AuditController;
import com.medilink.audit.AuditLogRepository;
import com.medilink.clinical.NotaClinicaRepository;
import com.medilink.clinical.RecetaRepository;
import com.medilink.passport.PasaporteRepository;
import com.medilink.common.Role;
import com.medilink.patient.PatientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuditController.class, ReportController.class})
class ReportesYAuditoriaTest extends PruebaWeb {
    @MockBean AuditLogRepository auditoria;
    @MockBean PatientRepository patients;
    @MockBean RecetaRepository recetas;
    @MockBean NotaClinicaRepository notas;
    @MockBean PasaporteRepository pasaportes;

    @Test
    void reporte_cuentaConsultasYPasaportesReales() throws Exception {
        org.mockito.Mockito.when(notas.countByTenantId(TENANT_A)).thenReturn(7L);
        org.mockito.Mockito.when(pasaportes.countByTenantOrigen(TENANT_A)).thenReturn(2L);
        mvc.perform(get("/reports/operativo").header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.consultas").value(7))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.pasaportes").value(2));
    }

    @Test
    void auditor_veAuditoria_200() throws Exception {
        mvc.perform(get("/audit").header("Authorization", token(Role.AUDITOR))).andExpect(status().isOk());
    }

    @Test
    void medico_noVeAuditoria_403() throws Exception {
        mvc.perform(get("/audit").header("Authorization", token(Role.MEDICO))).andExpect(status().isForbidden());
    }

    @Test
    void auditor_veReporte_200() throws Exception {
        mvc.perform(get("/reports/operativo").header("Authorization", token(Role.AUDITOR))).andExpect(status().isOk());
    }

    @Test
    void enfermeria_noVeReporte_403() throws Exception {
        mvc.perform(get("/reports/operativo").header("Authorization", token(Role.ENFERMERIA))).andExpect(status().isForbidden());
    }
}
