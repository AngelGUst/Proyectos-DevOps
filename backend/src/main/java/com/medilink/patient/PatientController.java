package com.medilink.patient;

import com.medilink.audit.AuditService;
import com.medilink.clinical.Expediente;
import com.medilink.clinical.ExpedienteRepository;
import com.medilink.config.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/patients")
public class PatientController {
    private final PatientRepository repo;
    private final ExpedienteRepository expedientes;
    private final AuditService audit;
    public PatientController(PatientRepository r, ExpedienteRepository e, AuditService a) { this.repo = r; this.expedientes = e; this.audit = a; }

    @GetMapping
    public List<Patient> list(@RequestParam(required=false) String q) {
        UUID tenantId = TenantContext.get();
        List<Patient> res = (q == null || q.isBlank()) ? repo.findByTenantId(tenantId) : repo.search(tenantId, q);
        audit.log(null, "READ", "Patient", null, "list/search");
        return res;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> get(@PathVariable UUID id) {
        Patient p = repo.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        audit.log(null, "READ", "Patient", id.toString(), "get");
        return ResponseEntity.ok(p);
    }

    @PostMapping
    public Patient create(@RequestBody Patient p) {
        UUID tenantId = TenantContext.get();
        p.setTenantId(tenantId);
        Patient saved = repo.save(p);
        // open expediente
        Expediente exp = Expediente.builder().tenantId(tenantId).pacienteId(saved.getId()).build();
        expedientes.save(exp);
        audit.log(null, "CREATE", "Patient", saved.getId().toString(), "create");
        return saved;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> update(@PathVariable UUID id, @RequestBody Patient p) {
        Patient existing = repo.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();
        existing.setNombre(p.getNombre());
        existing.setApellidoPaterno(p.getApellidoPaterno());
        existing.setApellidoMaterno(p.getApellidoMaterno());
        existing.setTelefono(p.getTelefono());
        existing.setCorreo(p.getCorreo());
        existing.setDireccion(p.getDireccion());
        existing.setAlergias(p.getAlergias());
        existing.setMedicamentosActuales(p.getMedicamentosActuales());
        existing.setTipoSangre(p.getTipoSangre());
        Patient saved = repo.save(existing);
        audit.log(null, "UPDATE", "Patient", id.toString(), "update");
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        Patient p = repo.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        p.setActivo(false);
        repo.save(p);
        audit.log(null, "DELETE_LOGICO", "Patient", id.toString(), "soft delete");
        return ResponseEntity.noContent().build();
    }
}
