package com.medilink.patient;

import com.medilink.PruebaWeb;
import com.medilink.audit.AuditService;
import com.medilink.clinical.ExpedienteRepository;
import com.medilink.common.Role;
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

@WebMvcTest(PatientController.class)
class PatientControllerTest extends PruebaWeb {
    @MockBean PatientRepository repo;
    @MockBean ExpedienteRepository expedientes;
    @MockBean AuditService audit;

    private static final String NUEVO = "{\"nombre\":\"Ana\",\"apellidoPaterno\":\"López\",\"curp\":\"\",\"sexo\":\"F\",\"telefono\":\"\",\"correo\":\"\",\"tipoSangre\":\"\"}";

    private Patient paciente(UUID tenant, String correo) {
        return Patient.builder().id(UUID.randomUUID()).tenantId(tenant).nombre("Ana").correo(correo).build();
    }

    @Test
    void medicoClinicaA_noVePacienteDeClinicaB_403() throws Exception {
        Patient p = paciente(TENANT_B, "x@correo.mx");
        when(repo.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(get("/patients/" + p.getId()).header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden());
    }

    @Test
    void paciente_veSuPropioPaciente_200() throws Exception {
        Patient p = paciente(TENANT_A, "ana@correo.mx");
        when(repo.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(get("/patients/" + p.getId()).header("Authorization", token(Role.PACIENTE, TENANT_A, "ana@correo.mx")))
                .andExpect(status().isOk());
    }

    @Test
    void paciente_noVeOtroPaciente_403() throws Exception {
        Patient p = paciente(TENANT_A, "otro@correo.mx");
        when(repo.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(get("/patients/" + p.getId()).header("Authorization", token(Role.PACIENTE, TENANT_A, "ana@correo.mx")))
                .andExpect(status().isForbidden());
    }

    @Test
    void paciente_consultaSuFichaSinConocerSuId_200() throws Exception {
        Patient p = paciente(TENANT_A, "ana@correo.mx");
        when(repo.findFirstByTenantIdAndCorreoIgnoreCase(TENANT_A, "ana@correo.mx")).thenReturn(Optional.of(p));
        mvc.perform(get("/patients/me").header("Authorization", token(Role.PACIENTE, TENANT_A, "ana@correo.mx")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(p.getId().toString()));
    }

    @Test
    void medico_noUsaPatientsMe_403() throws Exception {
        mvc.perform(get("/patients/me").header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden());
    }

    @Test
    void paciente_noPuedeListarPacientes_403() throws Exception {
        mvc.perform(get("/patients").header("Authorization", token(Role.PACIENTE, TENANT_A, "ana@correo.mx")))
                .andExpect(status().isForbidden());
    }

    @Test
    void enfermeria_noPuedeCrearPaciente_403() throws Exception {
        mvc.perform(post("/patients").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }

    @Test
    void recepcion_creaPaciente_200() throws Exception {
        when(repo.save(any())).thenAnswer(i -> {
            Patient p = i.getArgument(0);
            p.setId(UUID.randomUUID());
            return p;
        });
        mvc.perform(post("/patients").header("Authorization", token(Role.RECEPCION))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value(TENANT_A.toString()))
                .andExpect(jsonPath("$.curp").doesNotExist());
    }

    @Test
    void crearPaciente_sinNombre_400() throws Exception {
        mvc.perform(post("/patients").header("Authorization", token(Role.RECEPCION))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"apellidoPaterno\":\"López\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombre").exists());
        verify(repo, never()).save(any());
    }

    @Test
    void crearPaciente_curpInvalida_400() throws Exception {
        mvc.perform(post("/patients").header("Authorization", token(Role.RECEPCION))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Ana\",\"curp\":\"ABC\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.curp").exists());
    }

    @Test
    void recepcion_noPuedeBorrar_403() throws Exception {
        Patient p = paciente(TENANT_A, "x@correo.mx");
        when(repo.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(delete("/patients/" + p.getId()).header("Authorization", token(Role.RECEPCION)))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }

    @Test
    void adminClinica_noEditaPacienteDeOtraClinica_403() throws Exception {
        Patient p = paciente(TENANT_B, "x@correo.mx");
        when(repo.findById(p.getId())).thenReturn(Optional.of(p));
        mvc.perform(put("/patients/" + p.getId()).header("Authorization", token(Role.ADMIN_CLINICA))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Cambiado\"}"))
                .andExpect(status().isForbidden());
        verify(repo, never()).save(any());
    }
}
