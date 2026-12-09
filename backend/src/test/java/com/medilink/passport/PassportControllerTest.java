package com.medilink.passport;

import com.medilink.PruebaWeb;
import com.medilink.audit.AuditService;
import com.medilink.clinical.ExpedienteRepository;
import com.medilink.clinical.NotaClinicaRepository;
import com.medilink.common.Role;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PassportController.class)
class PassportControllerTest extends PruebaWeb {
    @MockBean PasaporteRepository repo;
    @MockBean PatientRepository patients;
    @MockBean ExpedienteRepository expedientes;
    @MockBean NotaClinicaRepository notas;
    @MockBean AuditService audit;

    @BeforeEach
    void guardar() {
        when(repo.save(any())).thenAnswer(i -> {
            Pasaporte p = i.getArgument(0);
            if (p.getId() == null) p.setId(UUID.randomUUID());
            return p;
        });
        when(patients.save(any())).thenAnswer(i -> {
            Patient p = i.getArgument(0);
            if (p.getId() == null) p.setId(UUID.randomUUID());
            return p;
        });
    }

    private Patient paciente(UUID tenant) {
        Patient p = Patient.builder().id(UUID.randomUUID()).tenantId(tenant).nombre("Ana").build();
        when(patients.findById(p.getId())).thenReturn(Optional.of(p));
        return p;
    }

    @Test
    void enfermeria_noUsaPasaporte_403() throws Exception {
        Patient p = paciente(TENANT_A);
        mvc.perform(post("/passport/generate").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pacienteId\":\"" + p.getId() + "\"}"))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }

    @Test
    void pasaporte_sinPaciente_400() throws Exception {
        mvc.perform(post("/passport/generate").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.pacienteId").exists());
    }

    @Test
    void generar_pacienteDeOtraClinica_403() throws Exception {
        Patient p = paciente(TENANT_B);
        mvc.perform(post("/passport/generate").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pacienteId\":\"" + p.getId() + "\"}"))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }

    @Test
    void generar_usaTenantDelToken() throws Exception {
        Patient p = paciente(TENANT_A);
        mvc.perform(post("/passport/generate").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pacienteId\":\"" + p.getId() + "\",\"tenantOrigen\":\"" + TENANT_B + "\",\"usuarioId\":\"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").exists());
        ArgumentCaptor<Pasaporte> pasaporte = ArgumentCaptor.forClass(Pasaporte.class);
        verify(repo, atLeastOnce()).save(pasaporte.capture());
        assertThat(pasaporte.getValue().getTenantOrigen()).isEqualTo(TENANT_A);
        verify(audit).log(eq(USUARIO), eq("CREATE"), eq("Pasaporte"), anyString(), anyString());
    }

    @Test
    void consumir_codigoNoNumerico_400() throws Exception {
        mvc.perform(post("/passport/consume").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"codigo\":\"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.codigo").exists());
    }

    @Test
    void consumir_usaTenantYUsuarioDelToken() throws Exception {
        Patient original = paciente(TENANT_A);
        Pasaporte p = Pasaporte.builder().id(UUID.randomUUID()).tenantOrigen(TENANT_A).pacienteId(original.getId())
                .estado("GENERADO").expiraEn(Instant.now().plusSeconds(3600)).build();
        when(repo.findByCodigoHash(anyString())).thenReturn(Optional.of(p));
        mvc.perform(post("/passport/consume").header("Authorization", token(Role.MEDICO, TENANT_B, "medico@otra.mx"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"12345678\",\"tenantDestino\":\"" + UUID.randomUUID() + "\",\"consumidoPor\":\"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isOk());
        assertThat(p.getTenantDestino()).isEqualTo(TENANT_B);
        assertThat(p.getConsumidoPorUsuario()).isEqualTo(USUARIO);
        ArgumentCaptor<Patient> copia = ArgumentCaptor.forClass(Patient.class);
        verify(patients).save(copia.capture());
        assertThat(copia.getValue().getTenantId()).isEqualTo(TENANT_B);
    }

    @Test
    void pasaportesPorTenantAjeno_403() throws Exception {
        mvc.perform(get("/passport/tenant/" + TENANT_B).header("Authorization", token(Role.ADMIN_CLINICA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void revocarPasaporteDeOtraClinica_403() throws Exception {
        Pasaporte p = Pasaporte.builder().id(UUID.randomUUID()).tenantOrigen(TENANT_B).estado("GENERADO").build();
        when(repo.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(post("/passport/" + p.getId() + "/revocar").header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }
}
