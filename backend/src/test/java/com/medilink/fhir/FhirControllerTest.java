package com.medilink.fhir;

import com.medilink.PruebaWeb;
import com.medilink.clinical.ExpedienteRepository;
import com.medilink.clinical.NotaClinicaRepository;
import com.medilink.common.Role;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FhirController.class)
class FhirControllerTest extends PruebaWeb {
    @MockBean PatientRepository patients;
    @MockBean ExpedienteRepository expedientes;
    @MockBean NotaClinicaRepository notas;

    @Test
    void recepcion_noUsaFhir_403() throws Exception {
        mvc.perform(get("/fhir/Patient").header("Authorization", token(Role.RECEPCION)))
                .andExpect(status().isForbidden());
    }

    @Test
    void medico_noVePacienteFhirDeOtraClinica_403() throws Exception {
        Patient p = Patient.builder().id(UUID.randomUUID()).tenantId(TENANT_B).nombre("Luis").build();
        when(patients.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(get("/fhir/Patient/" + p.getId()).header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden());
    }

    @Test
    void medico_noVeEncuentrosDeOtraClinica_403() throws Exception {
        Patient p = Patient.builder().id(UUID.randomUUID()).tenantId(TENANT_B).nombre("Luis").build();
        when(patients.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(get("/fhir/Encounter").param("pacienteId", p.getId().toString()).header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden());
    }
}
