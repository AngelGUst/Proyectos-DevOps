package com.medilink.consent;

import com.medilink.config.TenantContext;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
import com.medilink.security.Acceso;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/consents")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','MEDICO','RECEPCION')")
public class ConsentController {
    private final ConsentimientoRepository repo;
    private final PatientRepository patients;
    private final Acceso acceso;
    public ConsentController(ConsentimientoRepository r, PatientRepository p, Acceso a) {
        this.repo = r; this.patients = p; this.acceso = a;
    }

    @GetMapping
    public List<Consentimiento> list(@RequestParam UUID pacienteId) {
        return repo.findByTenantIdAndPacienteId(TenantContext.get(), pacienteId);
    }

    @PostMapping
    public ResponseEntity<Consentimiento> create(@Valid @RequestBody ConsentimientoRequest r) {
        Patient p = patients.findById(r.pacienteId()).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        acceso.exigirTenant(p.getTenantId());
        Consentimiento c = Consentimiento.builder()
                .tenantId(p.getTenantId())
                .pacienteId(p.getId())
                .tipo(r.tipo())
                .versionAviso(r.versionAviso())
                .fechaAceptacion(Instant.now())
                .build();
        return ResponseEntity.ok(repo.save(c));
    }
}
