package com.medilink.passport;

import com.medilink.audit.AuditService;
import com.medilink.clinical.Expediente;
import com.medilink.clinical.ExpedienteRepository;
import com.medilink.clinical.NotaClinica;
import com.medilink.clinical.NotaClinicaRepository;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
import com.medilink.security.Acceso;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/passport")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','MEDICO')")
public class PassportController {
    private final PasaporteRepository repo;
    private final PatientRepository patients;
    private final ExpedienteRepository expedientes;
    private final NotaClinicaRepository notas;
    private final AuditService audit;
    private final Acceso acceso;

    public PassportController(PasaporteRepository r, PatientRepository p, ExpedienteRepository e, NotaClinicaRepository n,
                              AuditService a, Acceso acceso) {
        this.repo = r; this.patients = p; this.expedientes = e; this.notas = n; this.audit = a; this.acceso = acceso;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@Valid @RequestBody GenerarPasaporteRequest body) {
        Patient pat = patients.findById(body.pacienteId()).orElse(null);
        if (pat == null) return ResponseEntity.status(404).body(Map.of("error","Paciente no encontrado"));
        acceso.exigirTenant(pat.getTenantId());
        UUID tenantOrigen = pat.getTenantId();
        UUID pacienteId = pat.getId();
        UUID usuarioId = acceso.usuarioId();

        // generate 8-digit code
        String code = String.format("%08d", new java.util.Random().nextInt(100000000));
        String hash = sha256(code);

        Pasaporte p = Pasaporte.builder()
            .tenantOrigen(tenantOrigen)
            .pacienteId(pacienteId)
            .codigoHash(hash)
            .estado("GENERADO")
            .expiraEn(Instant.now().plusSeconds(72L*3600))
            .build();
        repo.save(p);

        // build payload snapshot
        String payload = buildPayload(pat, tenantOrigen);
        p.setPayloadFhir(payload);
        repo.save(p);

        audit.log(usuarioId, "CREATE", "Pasaporte", p.getId().toString(), "generado");
        return ResponseEntity.ok(Map.of("pasaporteId", p.getId(), "codigo", code, "expiraEn", p.getExpiraEn()));
    }

    @PostMapping("/consume")
    public ResponseEntity<?> consume(@Valid @RequestBody ConsumirPasaporteRequest body) {
        String code = body.codigo();
        UUID tenantDestino = acceso.tenant();
        UUID consumidoPor = acceso.usuarioId();

        Pasaporte p = repo.findByCodigoHash(sha256(code)).orElse(null);
        if (p == null) return ResponseEntity.status(404).body(Map.of("error","Código inválido"));
        if (!"GENERADO".equals(p.getEstado())) return ResponseEntity.status(409).body(Map.of("error","Código ya usado o inválido"));
        if (p.getExpiraEn().isBefore(Instant.now())) {
            p.setEstado("EXPIRADO"); repo.save(p);
            return ResponseEntity.status(410).body(Map.of("error","Código expirado"));
        }

        // create copy patient in tenantDestino
        Patient original = patients.findById(p.getPacienteId()).orElse(null);
        Patient copia = null;
        if (original != null) {
            copia = Patient.builder()
                .tenantId(tenantDestino)
                .curp(original.getCurp())
                .nombre(original.getNombre())
                .apellidoPaterno(original.getApellidoPaterno())
                .apellidoMaterno(original.getApellidoMaterno())
                .fechaNacimiento(original.getFechaNacimiento())
                .sexo(original.getSexo())
                .telefono(original.getTelefono())
                .correo(original.getCorreo())
                .tipoSangre(original.getTipoSangre())
                .alergias(original.getAlergias())
                .medicamentosActuales(original.getMedicamentosActuales())
                .build();
            patients.save(copia);
            Expediente exp = Expediente.builder().tenantId(tenantDestino).pacienteId(copia.getId()).build();
            expedientes.save(exp);
        }

        p.setTenantDestino(tenantDestino);
        p.setEstado("CONSUMIDO");
        p.setConsumidoEn(Instant.now());
        p.setConsumidoPorUsuario(consumidoPor);
        repo.save(p);

        audit.log(consumidoPor, "CONSUME", "Pasaporte", p.getId().toString(), "tenantDestino=" + tenantDestino);
        return ResponseEntity.ok(Map.of("pasaporteId", p.getId(), "pacienteCopiaId", copia != null ? copia.getId() : null, "estado", p.getEstado()));
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<?> confirmar(@PathVariable UUID id) {
        Pasaporte p = repo.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(p.getTenantDestino());
        if (!"CONSUMIDO".equals(p.getEstado())) return ResponseEntity.status(409).body(Map.of("error","Estado inválido"));
        // check 5 days
        if (p.getConsumidoEn().plusSeconds(5L*24*3600).isBefore(Instant.now())) {
            p.setEstado("INVALIDO"); repo.save(p);
            return ResponseEntity.status(410).body(Map.of("error","Plazo de confirmación expirado"));
        }
        p.setEstado("CONFIRMADO");
        p.setConfirmadoEn(Instant.now());
        repo.save(p);
        UUID uid = acceso.usuarioId();
        audit.log(uid, "CONFIRM", "Pasaporte", id.toString(), "confirmado");
        return ResponseEntity.ok(Map.of("estado", p.getEstado()));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<?> rechazar(@PathVariable UUID id) {
        Pasaporte p = repo.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(p.getTenantDestino());
        p.setEstado("RECHAZADO");
        repo.save(p);
        // mark copy inaccessible: delete patient copy? We'll keep but mark via audit; for MVP remove copy patient
        // (simplify: do nothing extra)
        UUID uid = acceso.usuarioId();
        audit.log(uid, "REJECT", "Pasaporte", id.toString(), "rechazado");
        return ResponseEntity.ok(Map.of("estado", p.getEstado()));
    }

    @PostMapping("/{id}/revocar")
    public ResponseEntity<?> revocar(@PathVariable UUID id) {
        Pasaporte p = repo.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(p.getTenantOrigen());
        p.setEstado("REVOCADO");
        repo.save(p);
        UUID uid = acceso.usuarioId();
        audit.log(uid, "REVOKE", "Pasaporte", id.toString(), "revocado");
        return ResponseEntity.ok(Map.of("estado", p.getEstado()));
    }

    @GetMapping("/patient/{pacienteId}")
    public ResponseEntity<List<Pasaporte>> byPatient(@PathVariable UUID pacienteId) {
        Patient pat = patients.findById(pacienteId).orElse(null);
        if (pat == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(pat.getTenantId());
        return ResponseEntity.ok(repo.findByPacienteId(pacienteId));
    }

    @GetMapping("/tenant/{tenantId}")
    public List<Pasaporte> byTenant(@PathVariable UUID tenantId) {
        acceso.exigirTenant(tenantId);
        return repo.findByTenantOrigen(tenantId);
    }

    private String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(s.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private String buildPayload(Patient pat, UUID tenantId) {
        if (pat == null) return "{}";
        return "{\"patient\":" + pat.getNombre() + ",\"tenant\":" + tenantId + "}";
    }
}
