package com.medilink.report;

import com.medilink.clinical.NotaClinicaRepository;
import com.medilink.clinical.RecetaRepository;
import com.medilink.passport.PasaporteRepository;
import com.medilink.config.TenantContext;
import com.medilink.patient.PatientRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/reports")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','AUDITOR')")
public class ReportController {
    private final PatientRepository patients;
    private final RecetaRepository recetas;
    private final NotaClinicaRepository notas;
    private final PasaporteRepository pasaportes;
    public ReportController(PatientRepository p, RecetaRepository r, NotaClinicaRepository n, PasaporteRepository pa) {
        this.patients = p; this.recetas = r; this.notas = n; this.pasaportes = pa;
    }

    @GetMapping("/operativo")
    public Map<String,Object> operativo() {
        UUID tid = TenantContext.get();
        long np = patients.findByTenantId(tid).size();
        long nr = recetas.findByTenantId(tid).size();
        return Map.of("pacientes", np, "recetas", nr, "consultas", notas.countByTenantId(tid),
                "pasaportes", pasaportes.countByTenantOrigen(tid));
    }
}
