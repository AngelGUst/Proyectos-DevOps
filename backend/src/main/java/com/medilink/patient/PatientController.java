package com.medilink.patient;

import com.medilink.audit.AuditService;
import com.medilink.clinical.Expediente;
import com.medilink.clinical.ExpedienteRepository;
import com.medilink.config.TenantContext;
import com.medilink.security.Acceso;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/patients")
public class PatientController {
    private final PatientRepository repo;
    private final ExpedienteRepository expedientes;
    private final AuditService audit;
    private final Acceso acceso;
    public PatientController(PatientRepository r, ExpedienteRepository e, AuditService a, Acceso acceso) {
        this.repo = r; this.expedientes = e; this.audit = a; this.acceso = acceso;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','MEDICO','ENFERMERIA','RECEPCION')")
    public List<Patient> list(@RequestParam(required=false) String q) {
        UUID tenantId = TenantContext.get();
        List<Patient> res = (q == null || q.isBlank()) ? repo.findByTenantId(tenantId) : repo.search(tenantId, q);
        audit.log(acceso.usuarioId(), "READ", "Patient", null, "list/search");
        return res;
    }

    /** El paciente con sesión consulta su propia ficha sin conocer su id (se busca por su correo). */
    @GetMapping("/me")
    @PreAuthorize("hasRole('PACIENTE')")
    public ResponseEntity<Patient> me() {
        return repo.findFirstByTenantIdAndCorreoIgnoreCase(acceso.tenant(), acceso.correo())
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','MEDICO','ENFERMERIA','RECEPCION','PACIENTE')")
    public ResponseEntity<Patient> get(@PathVariable UUID id) {
        Patient p = repo.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        acceso.exigirPacientePropio(p);
        audit.log(acceso.usuarioId(), "READ", "Patient", id.toString(), "get");
        return ResponseEntity.ok(p);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','MEDICO','RECEPCION')")
    public Patient create(@Valid @RequestBody PacienteRequest r) {
        UUID tenantId = TenantContext.get();
        Patient p = Patient.builder()
                .tenantId(tenantId)
                .nombre(r.nombre())
                .apellidoPaterno(vacioANull(r.apellidoPaterno()))
                .apellidoMaterno(vacioANull(r.apellidoMaterno()))
                .curp(vacioANull(r.curp()))
                .fechaNacimiento(r.fechaNacimiento())
                .sexo(vacioANull(r.sexo()))
                .telefono(vacioANull(r.telefono()))
                .correo(vacioANull(r.correo()))
                .direccion(vacioANull(r.direccion()))
                .tipoSangre(vacioANull(r.tipoSangre()))
                .alergias(vacioANull(r.alergias()))
                .medicamentosActuales(vacioANull(r.medicamentosActuales()))
                .build();
        Patient saved = repo.save(p);
        // open expediente
        Expediente exp = Expediente.builder().tenantId(tenantId).pacienteId(saved.getId()).build();
        expedientes.save(exp);
        audit.log(acceso.usuarioId(), "CREATE", "Patient", saved.getId().toString(), "create");
        return saved;
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','MEDICO','RECEPCION')")
    public ResponseEntity<Patient> update(@PathVariable UUID id, @Valid @RequestBody PacienteRequest r) {
        Patient existing = repo.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();
        acceso.exigirPacientePropio(existing);
        existing.setNombre(r.nombre());
        existing.setApellidoPaterno(vacioANull(r.apellidoPaterno()));
        existing.setApellidoMaterno(vacioANull(r.apellidoMaterno()));
        existing.setTelefono(vacioANull(r.telefono()));
        existing.setCorreo(vacioANull(r.correo()));
        existing.setDireccion(vacioANull(r.direccion()));
        existing.setAlergias(vacioANull(r.alergias()));
        existing.setMedicamentosActuales(vacioANull(r.medicamentosActuales()));
        existing.setTipoSangre(vacioANull(r.tipoSangre()));
        Patient saved = repo.save(existing);
        audit.log(acceso.usuarioId(), "UPDATE", "Patient", id.toString(), "update");
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        Patient p = repo.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        acceso.exigirPacientePropio(p);
        p.setActivo(false);
        repo.save(p);
        audit.log(acceso.usuarioId(), "DELETE_LOGICO", "Patient", id.toString(), "soft delete");
        return ResponseEntity.noContent().build();
    }

    /** Los formularios mandan '' en los campos vacíos; se guardan como null (curp es unique). */
    private static String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
