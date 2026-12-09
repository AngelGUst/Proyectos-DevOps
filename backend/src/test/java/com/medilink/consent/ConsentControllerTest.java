package com.medilink.consent;

import com.medilink.PruebaWeb;
import com.medilink.common.Role;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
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

@WebMvcTest(ConsentController.class)
class ConsentControllerTest extends PruebaWeb {
    @MockBean ConsentimientoRepository repo;
    @MockBean PatientRepository patients;

    private static final String CUERPO = "{\"pacienteId\":\"%s\",\"tipo\":\"%s\",\"versionAviso\":\"v1.0\"}";

    @Test
    void consentimiento_sinPaciente_400() throws Exception {
        mvc.perform(post("/consents").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"tipo\":\"TRATAMIENTO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.pacienteId").exists());
        verify(repo, never()).save(any());
    }

    @Test
    void consentimiento_tipoInvalido_400() throws Exception {
        mvc.perform(post("/consents").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO.formatted(UUID.randomUUID(), "CUALQUIERA")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.tipo").exists());
        verify(repo, never()).save(any());
    }

    @Test
    void enfermeria_noCreaConsentimiento_403() throws Exception {
        mvc.perform(post("/consents").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO.formatted(UUID.randomUUID(), "TRATAMIENTO")))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }

    @Test
    void consentimiento_pacienteDeOtraClinica_403() throws Exception {
        Patient p = Patient.builder().id(UUID.randomUUID()).tenantId(TENANT_B).nombre("Ana").build();
        when(patients.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(post("/consents").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO.formatted(p.getId(), "TRATAMIENTO")))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }

    @Test
    void medico_creaConsentimientoDeSuClinica_200() throws Exception {
        Patient p = Patient.builder().id(UUID.randomUUID()).tenantId(TENANT_A).nombre("Ana").build();
        when(patients.findById(p.getId())).thenReturn(Optional.of(p));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/consents").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO.formatted(p.getId(), "TRATAMIENTO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value(TENANT_A.toString()))
                .andExpect(jsonPath("$.fechaAceptacion").exists());
    }
}
