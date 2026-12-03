package com.medilink.clinical;

import com.medilink.audit.AuditService;
import com.medilink.config.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/clinical")
public class ClinicalController {
    private final ExpedienteRepository expedientes;
    private final NotaClinicaRepository notas;
    private final SignoVitalRepository signos;
    private final DiagnosticoRepository diagnosticos;
    private final RecetaRepository recetas;
    private final AuditService audit;

    public ClinicalController(ExpedienteRepository e, NotaClinicaRepository n, SignoVitalRepository s,
                              DiagnosticoRepository d, RecetaRepository r, AuditService a) {
        this.expedientes = e; this.notas = n; this.signos = s; this.diagnosticos = d; this.recetas = r; this.audit = a;
    }

    // Expediente by patient
    @GetMapping("/expediente/{pacienteId}")
    public ResponseEntity<Expediente> expediente(@PathVariable UUID pacienteId) {
        UUID tenantId = TenantContext.get();
        return expedientes.findByTenantIdAndPacienteId(tenantId, pacienteId)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Notes
    @GetMapping("/expedientes/{expedienteId}/notas")
    public List<NotaClinica> notas(@PathVariable UUID expedienteId) {
        UUID tenantId = TenantContext.get();
        return notas.findByTenantIdAndExpedienteIdOrderByVersionDesc(tenantId, expedienteId);
    }

    @PostMapping("/notas")
    public NotaClinica crearNota(@RequestBody Map<String,Object> body) {
        UUID tenantId = TenantContext.get();
        UUID expedienteId = UUID.fromString((String) body.get("expedienteId"));
        UUID autorId = UUID.fromString((String) body.get("autorId"));
        // version
        int v = notas.findTopByTenantIdAndExpedienteIdOrderByVersionDesc(tenantId, expedienteId)
                .map(n -> n.getVersion() + 1).orElse(1);
        UUID previa = notas.findTopByTenantIdAndExpedienteIdOrderByVersionDesc(tenantId, expedienteId)
                .map(NotaClinica::getId).orElse(null);

        NotaClinica n = NotaClinica.builder()
                .tenantId(tenantId)
                .expedienteId(expedienteId)
                .version(v)
                .versionPreviaId(previa)
                .autorId(autorId)
                .motivoConsulta((String) body.get("motivoConsulta"))
                .antecedentes((String) body.get("antecedentes"))
                .exploracion((String) body.get("exploracion"))
                .diagnostico((String) body.get("diagnostico"))
                .plan((String) body.get("plan"))
                .tratamiento((String) body.get("tratamiento"))
                .build();
        NotaClinica saved = notas.save(n);
        audit.log(autorId, "CREATE", "NotaClinica", saved.getId().toString(), "version " + v);
        return saved;
    }

    @PostMapping("/notas/{id}/firmar")
    public ResponseEntity<NotaClinica> firmar(@PathVariable UUID id, @RequestBody Map<String,Object> body) {
        NotaClinica n = notas.findById(id).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();
        n.setFirmada(true);
        n.setFirmadaEn(Instant.now());
        NotaClinica saved = notas.save(n);
        audit.log(UUID.fromString((String) body.get("autorId")), "SIGN", "NotaClinica", id.toString(), "firmar");
        return ResponseEntity.ok(saved);
    }

    // Vital signs
    @GetMapping("/expedientes/{expedienteId}/signos")
    public List<SignoVital> signos(@PathVariable UUID expedienteId) {
        UUID tenantId = TenantContext.get();
        return signos.findByTenantIdAndExpedienteIdOrderByTomadoEnDesc(tenantId, expedienteId);
    }

    @PostMapping("/signos")
    public SignoVital crearSigno(@RequestBody Map<String,Object> body) {
        UUID tenantId = TenantContext.get();
        UUID expedienteId = UUID.fromString((String) body.get("expedienteId"));
        UUID tomadoPor = UUID.fromString((String) body.get("tomadoPor"));
        SignoVital s = SignoVital.builder()
            .tenantId(tenantId)
            .expedienteId(expedienteId)
            .notaId(body.get("notaId") != null ? UUID.fromString((String) body.get("notaId")) : null)
            .temperatura(toD(body.get("temperatura")))
            .presionSistolica(toI(body.get("presionSistolica")))
            .presionDiastolica(toI(body.get("presionDiastolica")))
            .frecuenciaCardiaca(toI(body.get("frecuenciaCardiaca")))
            .frecuenciaRespiratoria(toI(body.get("frecuenciaRespiratoria")))
            .saturacionO2(toD(body.get("saturacionO2")))
            .peso(toD(body.get("peso")))
            .talla(toD(body.get("talla")))
            .tomadoPor(tomadoPor)
            .build();
        if (s.getPeso() != null && s.getTalla() != null && s.getTalla() > 0) {
            double m = s.getTalla()/100.0;
            s.setImc(s.getPeso()/(m*m));
        }
        SignoVital saved = signos.save(s);
        audit.log(tomadoPor, "CREATE", "SignoVital", saved.getId().toString(), "create");
        return saved;
    }

    // Diagnoses
    @PostMapping("/diagnosticos")
    public Diagnostico crearDiag(@RequestBody Map<String,Object> body) {
        UUID tenantId = TenantContext.get();
        Diagnostico d = Diagnostico.builder()
            .tenantId(tenantId)
            .notaId(UUID.fromString((String) body.get("notaId")))
            .codigoCie10((String) body.get("codigoCie10"))
            .codigoSnomed((String) body.get("codigoSnomed"))
            .descripcion((String) body.get("descripcion"))
            .tipo((String) body.getOrDefault("tipo","PRINCIPAL"))
            .build();
        return diagnosticos.save(d);
    }

    @GetMapping("/notas/{notaId}/diagnosticos")
    public List<Diagnostico> diags(@PathVariable UUID notaId) {
        UUID tenantId = TenantContext.get();
        return diagnosticos.findByTenantIdAndNotaId(tenantId, notaId);
    }

    // Prescriptions
    @PostMapping("/recetas")
    public Receta crearReceta(@RequestBody Map<String,Object> body) {
        UUID tenantId = TenantContext.get();
        UUID notaId = UUID.fromString((String) body.get("notaId"));
        UUID emitidoPor = UUID.fromString((String) body.get("emitidoPor"));
        String folio = "RX-" + System.currentTimeMillis();
        Receta r = Receta.builder()
            .tenantId(tenantId)
            .notaId(notaId)
            .folio(folio)
            .medicamentos((String) body.get("medicamentos"))
            .vigencia(Instant.now().plusSeconds(30L*24*3600))
            .emitidoPor(emitidoPor)
            .build();
        Receta saved = recetas.save(r);
        audit.log(emitidoPor, "CREATE", "Receta", saved.getId().toString(), "folio " + folio);
        return saved;
    }

    private Double toD(Object o) { if (o == null) return null; return Double.valueOf(o.toString()); }
    private Integer toI(Object o) { if (o == null) return null; return Integer.valueOf(o.toString()); }
}
