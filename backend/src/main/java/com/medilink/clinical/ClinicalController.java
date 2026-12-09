package com.medilink.clinical;

import com.medilink.audit.AuditService;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
import com.medilink.security.Acceso;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/clinical")
public class ClinicalController {
    private static final String LECTURA = "hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','MEDICO','ENFERMERIA','PACIENTE')";
    private static final String MEDICO = "hasAnyRole('SUPER_ADMIN','MEDICO')";

    private final ExpedienteRepository expedientes;
    private final NotaClinicaRepository notas;
    private final SignoVitalRepository signos;
    private final DiagnosticoRepository diagnosticos;
    private final RecetaRepository recetas;
    private final AuditService audit;
    private final PatientRepository patients;
    private final Acceso acceso;

    public ClinicalController(ExpedienteRepository e, NotaClinicaRepository n, SignoVitalRepository s,
                              DiagnosticoRepository d, RecetaRepository r, AuditService a,
                              PatientRepository p, Acceso acceso) {
        this.expedientes = e; this.notas = n; this.signos = s; this.diagnosticos = d; this.recetas = r; this.audit = a;
        this.patients = p; this.acceso = acceso;
    }

    // Expediente by patient
    @GetMapping("/expediente/{pacienteId}")
    @PreAuthorize(LECTURA)
    public ResponseEntity<Expediente> expediente(@PathVariable UUID pacienteId) {
        Patient p = patients.findById(pacienteId).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        acceso.exigirPacientePropio(p);
        return expedientes.findByTenantIdAndPacienteId(p.getTenantId(), pacienteId)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Notes
    @GetMapping("/expedientes/{expedienteId}/notas")
    @PreAuthorize(LECTURA)
    public ResponseEntity<List<NotaClinica>> notas(@PathVariable UUID expedienteId) {
        Expediente e = expedientes.findById(expedienteId).orElse(null);
        if (e == null) return ResponseEntity.notFound().build();
        pacienteDelExpediente(e);
        return ResponseEntity.ok(notas.findByTenantIdAndExpedienteIdOrderByVersionDesc(e.getTenantId(), expedienteId));
    }

    @PostMapping("/notas")
    @PreAuthorize(MEDICO)
    public ResponseEntity<NotaClinica> crearNota(@Valid @RequestBody NotaRequest r) {
        Expediente e = expedientes.findById(r.expedienteId()).orElse(null);
        if (e == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(e.getTenantId());
        UUID tenantId = e.getTenantId();
        UUID autorId = acceso.usuarioId();
        // version
        Optional<NotaClinica> ultima = notas.findTopByTenantIdAndExpedienteIdOrderByVersionDesc(tenantId, e.getId());
        int v = ultima.map(n -> n.getVersion() + 1).orElse(1);
        UUID previa = ultima.map(NotaClinica::getId).orElse(null);

        NotaClinica n = NotaClinica.builder()
                .tenantId(tenantId)
                .expedienteId(e.getId())
                .version(v)
                .versionPreviaId(previa)
                .autorId(autorId)
                .motivoConsulta(r.motivoConsulta())
                .antecedentes(r.antecedentes())
                .exploracion(r.exploracion())
                .diagnostico(r.diagnostico())
                .plan(r.plan())
                .tratamiento(r.tratamiento())
                .build();
        NotaClinica saved = notas.save(n);
        audit.log(autorId, "CREATE", "NotaClinica", saved.getId().toString(), "version " + v);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/notas/{id}/firmar")
    @PreAuthorize(MEDICO)
    public ResponseEntity<NotaClinica> firmar(@PathVariable UUID id) {
        NotaClinica n = notas.findById(id).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(n.getTenantId());
        n.setFirmada(true);
        n.setFirmadaEn(Instant.now());
        NotaClinica saved = notas.save(n);
        audit.log(acceso.usuarioId(), "SIGN", "NotaClinica", id.toString(), "firmar");
        return ResponseEntity.ok(saved);
    }

    // Vital signs
    @GetMapping("/expedientes/{expedienteId}/signos")
    @PreAuthorize(LECTURA)
    public ResponseEntity<List<SignoVital>> signos(@PathVariable UUID expedienteId) {
        Expediente e = expedientes.findById(expedienteId).orElse(null);
        if (e == null) return ResponseEntity.notFound().build();
        pacienteDelExpediente(e);
        return ResponseEntity.ok(signos.findByTenantIdAndExpedienteIdOrderByTomadoEnDesc(e.getTenantId(), expedienteId));
    }

    @PostMapping("/signos")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MEDICO','ENFERMERIA')")
    public ResponseEntity<SignoVital> crearSigno(@Valid @RequestBody SignoRequest r) {
        Expediente e = expedientes.findById(r.expedienteId()).orElse(null);
        if (e == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(e.getTenantId());
        UUID tomadoPor = acceso.usuarioId();
        SignoVital s = SignoVital.builder()
            .tenantId(e.getTenantId())
            .expedienteId(e.getId())
            .notaId(r.notaId())
            .temperatura(r.temperatura())
            .presionSistolica(r.presionSistolica())
            .presionDiastolica(r.presionDiastolica())
            .frecuenciaCardiaca(r.frecuenciaCardiaca())
            .frecuenciaRespiratoria(r.frecuenciaRespiratoria())
            .saturacionO2(r.saturacionO2())
            .peso(r.peso())
            .talla(r.talla())
            .tomadoPor(tomadoPor)
            .build();
        if (s.getPeso() != null && s.getTalla() != null && s.getTalla() > 0) {
            double m = s.getTalla()/100.0;
            s.setImc(s.getPeso()/(m*m));
        }
        SignoVital saved = signos.save(s);
        audit.log(tomadoPor, "CREATE", "SignoVital", saved.getId().toString(), "create");
        return ResponseEntity.ok(saved);
    }

    // Diagnoses
    @PostMapping("/diagnosticos")
    @PreAuthorize(MEDICO)
    public ResponseEntity<Diagnostico> crearDiag(@Valid @RequestBody DiagnosticoRequest r) {
        NotaClinica n = notas.findById(r.notaId()).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(n.getTenantId());
        Diagnostico d = Diagnostico.builder()
            .tenantId(n.getTenantId())
            .notaId(n.getId())
            .codigoCie10(r.codigoCie10())
            .codigoSnomed(r.codigoSnomed())
            .descripcion(r.descripcion())
            .tipo(r.tipo() != null ? r.tipo() : "PRINCIPAL")
            .build();
        return ResponseEntity.ok(diagnosticos.save(d));
    }

    @GetMapping("/notas/{notaId}/diagnosticos")
    @PreAuthorize(LECTURA)
    public ResponseEntity<List<Diagnostico>> diags(@PathVariable UUID notaId) {
        NotaClinica n = notas.findById(notaId).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();
        Expediente e = expedientes.findById(n.getExpedienteId())
                .orElseThrow(() -> new AccessDeniedException("Expediente inexistente"));
        pacienteDelExpediente(e);
        return ResponseEntity.ok(diagnosticos.findByTenantIdAndNotaId(n.getTenantId(), notaId));
    }

    // Prescriptions
    @PostMapping("/recetas")
    @PreAuthorize(MEDICO)
    public ResponseEntity<Receta> crearReceta(@Valid @RequestBody RecetaRequest r) {
        NotaClinica n = notas.findById(r.notaId()).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(n.getTenantId());
        UUID emitidoPor = acceso.usuarioId();
        String folio = "RX-" + System.currentTimeMillis();
        Receta receta = Receta.builder()
            .tenantId(n.getTenantId())
            .notaId(n.getId())
            .folio(folio)
            .medicamentos(r.medicamentos())
            .vigencia(Instant.now().plusSeconds(30L*24*3600))
            .emitidoPor(emitidoPor)
            .build();
        Receta saved = recetas.save(receta);
        audit.log(emitidoPor, "CREATE", "Receta", saved.getId().toString(), "folio " + folio);
        return ResponseEntity.ok(saved);
    }

    /** Carga el paciente dueño del expediente y comprueba que el usuario puede verlo. */
    private Patient pacienteDelExpediente(Expediente e) {
        Patient p = patients.findById(e.getPacienteId())
                .orElseThrow(() -> new AccessDeniedException("Paciente inexistente"));
        acceso.exigirPacientePropio(p);
        return p;
    }
}
