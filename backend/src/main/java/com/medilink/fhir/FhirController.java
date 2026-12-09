package com.medilink.fhir;

import com.medilink.clinical.Expediente;
import com.medilink.clinical.ExpedienteRepository;
import com.medilink.clinical.NotaClinica;
import com.medilink.clinical.NotaClinicaRepository;
import com.medilink.config.TenantContext;
import com.medilink.patient.Patient;
import com.medilink.patient.PatientRepository;
import com.medilink.security.Acceso;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/fhir")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','MEDICO')")
public class FhirController {
    private final PatientRepository patients;
    private final ExpedienteRepository expedientes;
    private final NotaClinicaRepository notas;
    private final Acceso acceso;

    public FhirController(PatientRepository p, ExpedienteRepository e, NotaClinicaRepository n, Acceso acceso) {
        this.patients = p; this.expedientes = e; this.notas = n; this.acceso = acceso;
    }

    @GetMapping("/Patient")
    public Map<String,Object> searchPatients() {
        UUID tid = TenantContext.get();
        List<Map<String,Object>> entries = new ArrayList<>();
        for (Patient p : patients.findByTenantId(tid)) {
            entries.add(Map.of("resource", toPatient(p)));
        }
        return Map.of("resourceType","Bundle","type","searchset","total",entries.size(),"entry",entries);
    }

    @GetMapping("/Patient/{id}")
    public Map<String,Object> getPatient(@PathVariable UUID id) {
        Patient p = patients.findById(id).orElse(null);
        if (p == null) return Map.of("resourceType","OperationOutcome","issue",List.of(Map.of("severity","error","code","not-found")));
        acceso.exigirTenant(p.getTenantId());
        return toPatient(p);
    }

    @GetMapping("/Encounter")
    public Map<String,Object> encounters(@RequestParam UUID pacienteId) {
        Patient p = patients.findById(pacienteId).orElse(null);
        if (p == null) return Map.of("resourceType","OperationOutcome","issue",List.of(Map.of("severity","error","code","not-found")));
        acceso.exigirTenant(p.getTenantId());
        UUID tid = p.getTenantId();
        Optional<Expediente> exp = expedientes.findByTenantIdAndPacienteId(tid, pacienteId);
        List<Map<String,Object>> entries = new ArrayList<>();
        if (exp.isPresent()) {
            for (NotaClinica n : notas.findByTenantIdAndExpedienteIdOrderByVersionDesc(tid, exp.get().getId())) {
                entries.add(Map.of("resource", Map.of(
                    "resourceType","Encounter",
                    "id", n.getId().toString(),
                    "status", n.isFirmada() ? "finished" : "in-progress",
                    "subject", Map.of("reference","Patient/"+pacienteId),
                    "reasonCode", List.of(Map.of("text", n.getMotivoConsulta()))
                )));
            }
        }
        return Map.of("resourceType","Bundle","type","searchset","total",entries.size(),"entry",entries);
    }

    private Map<String,Object> toPatient(Patient p) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("resourceType","Patient");
        m.put("id", p.getId().toString());
        m.put("identifier", List.of(Map.of("system","urn:oid:2.16.840.1.113883.3.42.10001","value", p.getCurp() != null ? p.getCurp() : "")));
        m.put("name", List.of(Map.of("family", (p.getApellidoPaterno()!=null?p.getApellidoPaterno():"") + " " + (p.getApellidoMaterno()!=null?p.getApellidoMaterno():""), "given", List.of(p.getNombre()))));
        m.put("gender", "M".equals(p.getSexo()) ? "male" : "female");
        m.put("birthDate", p.getFechaNacimiento() != null ? p.getFechaNacimiento().toString() : null);
        m.put("telecom", List.of(Map.of("system","phone","value", p.getTelefono()!=null?p.getTelefono():"")));
        return m;
    }
}
