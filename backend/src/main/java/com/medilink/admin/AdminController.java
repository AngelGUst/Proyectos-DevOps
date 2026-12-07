package com.medilink.admin;

import com.medilink.config.TenantContext;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final PlanRepository plans;
    private final SuscripcionRepository subs;
    private final com.medilink.tenant.TenantRepository tenants;
    public AdminController(PlanRepository p, SuscripcionRepository s, com.medilink.tenant.TenantRepository t) {
        this.plans = p; this.subs = s; this.tenants = t;
    }
    @GetMapping("/plans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public List<Plan> plans() { return plans.findAll(); }

    @PostMapping("/plans")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Plan createPlan(@Valid @RequestBody PlanRequest p) {
        return plans.save(Plan.builder().nombre(p.nombre()).maxMedicos(p.maxMedicos())
                .modulos(p.modulos()).precioMensual(p.precioMensual()).build());
    }

    @GetMapping("/subscription")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public ResponseEntity<Suscripcion> subscription() {
        UUID tid = TenantContext.get();
        return subs.findByTenantId(tid).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/subscription")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public Suscripcion setSubscription(@Valid @RequestBody SuscripcionRequest body) {
        UUID tid = TenantContext.get();
        Suscripcion s = subs.findByTenantId(tid).orElse(Suscripcion.builder().tenantId(tid).build());
        s.setPlanId(body.planId());
        s.setEstado(body.estado() != null ? body.estado() : "ACTIVA");
        s.setInicio(java.time.Instant.now());
        return subs.save(s);
    }

    @GetMapping("/metrics")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Map<String,Object> metrics() {
        long total = tenants.count();
        long active = tenants.findAll().stream().filter(t -> "ACTIVO".equals(t.getEstado())).count();
        return Map.of("tenantsTotal", total, "tenantsActivos", active, "mrr", active * 1999.0);
    }
}
