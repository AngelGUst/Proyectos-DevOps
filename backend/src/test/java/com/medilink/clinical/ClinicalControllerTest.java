package com.medilink.clinical;

import com.medilink.PruebaWeb;
import com.medilink.audit.AuditService;
import com.medilink.common.Role;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClinicalController.class)
class ClinicalControllerTest extends PruebaWeb {
    @MockBean ExpedienteRepository expedientes;
    @MockBean NotaClinicaRepository notas;
    @MockBean SignoVitalRepository signos;
    @MockBean DiagnosticoRepository diagnosticos;
    @MockBean RecetaRepository recetas;
    @MockBean AuditService audit;
    @MockBean PatientRepository patients;

    private Patient pacienteA;
    private Expediente expedienteA;
    private Patient pacienteB;
    private Expediente expedienteB;

    @BeforeEach
    void datos() {
        pacienteA = Patient.builder().id(UUID.randomUUID()).tenantId(TENANT_A).nombre("Ana").correo("ana@correo.mx").build();
        expedienteA = Expediente.builder().id(UUID.randomUUID()).tenantId(TENANT_A).pacienteId(pacienteA.getId()).build();
        pacienteB = Patient.builder().id(UUID.randomUUID()).tenantId(TENANT_B).nombre("Luis").correo("luis@correo.mx").build();
        expedienteB = Expediente.builder().id(UUID.randomUUID()).tenantId(TENANT_B).pacienteId(pacienteB.getId()).build();
        for (Patient p : List.of(pacienteA, pacienteB)) when(patients.findById(p.getId())).thenReturn(Optional.of(p));
        for (Expediente e : List.of(expedienteA, expedienteB)) when(expedientes.findById(e.getId())).thenReturn(Optional.of(e));
        when(expedientes.findByTenantIdAndPacienteId(TENANT_A, pacienteA.getId())).thenReturn(Optional.of(expedienteA));
        when(notas.save(any())).thenAnswer(i -> conId((NotaClinica) i.getArgument(0)));
        when(signos.save(any())).thenAnswer(i -> { SignoVital s = i.getArgument(0); s.setId(UUID.randomUUID()); return s; });
    }

    private static NotaClinica conId(NotaClinica n) {
        if (n.getId() == null) n.setId(UUID.randomUUID());
        return n;
    }

    private String signos(String extra) {
        return "{\"expedienteId\":\"" + expedienteA.getId() + "\"" + extra + "}";
    }

    @Test
    void enfermeria_registraSignos_200() throws Exception {
        mvc.perform(post("/clinical/signos").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON).content(signos(",\"peso\":70,\"talla\":170")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tomadoPor").value(USUARIO.toString()));
    }

    @Test
    void enfermeria_noCreaNota_403() throws Exception {
        mvc.perform(post("/clinical/notas").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expedienteId\":\"" + expedienteA.getId() + "\",\"motivoConsulta\":\"Dolor\"}"))
                .andExpect(status().isForbidden());
        verify(notas, never()).save(any());
    }

    @Test
    void recepcion_noVeExpediente_403() throws Exception {
        mvc.perform(get("/clinical/expediente/" + pacienteA.getId()).header("Authorization", token(Role.RECEPCION)))
                .andExpect(status().isForbidden());
    }

    @Test
    void medico_creaNota_usaAutorDelToken() throws Exception {
        UUID otro = UUID.randomUUID();
        mvc.perform(post("/clinical/notas").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expedienteId\":\"" + expedienteA.getId() + "\",\"autorId\":\"" + otro + "\",\"motivoConsulta\":\"Dolor\"}"))
                .andExpect(status().isOk());
        ArgumentCaptor<NotaClinica> nota = ArgumentCaptor.forClass(NotaClinica.class);
        verify(notas).save(nota.capture());
        assertThat(nota.getValue().getAutorId()).isEqualTo(USUARIO);
        assertThat(nota.getValue().getTenantId()).isEqualTo(TENANT_A);
    }

    @Test
    void medico_noCreaNotaEnExpedienteDeOtraClinica_403() throws Exception {
        mvc.perform(post("/clinical/notas").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expedienteId\":\"" + expedienteB.getId() + "\",\"motivoConsulta\":\"Dolor\"}"))
                .andExpect(status().isForbidden());
        verify(notas, never()).save(any());
    }

    @Test
    void signos_pesoNoNumerico_400() throws Exception {
        mvc.perform(post("/clinical/signos").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON).content(signos(",\"peso\":\"abc\"")))
                .andExpect(status().isBadRequest());
        verify(signos, never()).save(any());
    }

    @Test
    void signos_temperaturaFueraDeRango_400() throws Exception {
        mvc.perform(post("/clinical/signos").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON).content(signos(",\"temperatura\":80")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.temperatura").exists());
        verify(signos, never()).save(any());
    }

    @Test
    void signos_camposVacios_200() throws Exception {
        mvc.perform(post("/clinical/signos").header("Authorization", token(Role.ENFERMERIA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signos(",\"temperatura\":\"\",\"presionSistolica\":\"\",\"peso\":\"\",\"talla\":\"\"")))
                .andExpect(status().isOk());
    }

    @Test
    void paciente_veSuExpediente_200() throws Exception {
        mvc.perform(get("/clinical/expediente/" + pacienteA.getId())
                        .header("Authorization", token(Role.PACIENTE, TENANT_A, "ana@correo.mx")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expedienteA.getId().toString()));
    }

    @Test
    void paciente_noVeExpedienteAjeno_403() throws Exception {
        mvc.perform(get("/clinical/expedientes/" + expedienteA.getId() + "/notas")
                        .header("Authorization", token(Role.PACIENTE, TENANT_A, "otro@correo.mx")))
                .andExpect(status().isForbidden());
    }

    @Test
    void medico_noVeSignosDeOtraClinica_403() throws Exception {
        mvc.perform(get("/clinical/expedientes/" + expedienteB.getId() + "/signos").header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden());
    }

    @Test
    void firmarNotaDeOtraClinica_403() throws Exception {
        NotaClinica n = NotaClinica.builder().id(UUID.randomUUID()).tenantId(TENANT_B).expedienteId(expedienteB.getId()).build();
        when(notas.findById(n.getId())).thenReturn(Optional.of(n));
        mvc.perform(post("/clinical/notas/" + n.getId() + "/firmar").header("Authorization", token(Role.MEDICO)))
                .andExpect(status().isForbidden());
        verify(notas, never()).save(any());
    }

    @Test
    void diagnostico_sinDescripcion_400() throws Exception {
        mvc.perform(post("/clinical/diagnosticos").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notaId\":\"" + UUID.randomUUID() + "\",\"codigoCie10\":\"J03.9\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.descripcion").exists());
        verify(diagnosticos, never()).save(any());
    }

    @Test
    void receta_usaEmisorDelToken() throws Exception {
        NotaClinica n = NotaClinica.builder().id(UUID.randomUUID()).tenantId(TENANT_A).expedienteId(expedienteA.getId()).build();
        when(notas.findById(n.getId())).thenReturn(Optional.of(n));
        when(recetas.save(any())).thenAnswer(i -> { Receta r = i.getArgument(0); r.setId(UUID.randomUUID()); return r; });
        mvc.perform(post("/clinical/recetas").header("Authorization", token(Role.MEDICO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notaId\":\"" + n.getId() + "\",\"emitidoPor\":\"" + UUID.randomUUID() + "\",\"medicamentos\":\"Paracetamol\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emitidoPor").value(USUARIO.toString()));
    }
}
