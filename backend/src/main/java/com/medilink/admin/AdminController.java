package com.medilink.admin;

import com.medilink.config.TenantContext;
import org.springframework.http.ResponseEntity;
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
    public List<Plan> plans() { return plans.findAll(); }

    @PostMapping("/plans")
    public Plan createPlan(@RequestBody Plan p) { return plans.save(p); }

    @GetMapping("/subscription")
    public ResponseEntity<Suscripcion> subscription() {
        UUID tid = TenantContext.get();
        return subs.findByTenantId(tid).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/subscription")
    public Suscripcion setSubscription(@RequestBody Map<String,Object> body) {
        UUID tid = TenantContext.get();
        Suscripcion s = subs.findByTenantId(tid).orElse(Suscripcion.builder().tenantId(tid).build());
        if (body.containsKey("planId")) s.setPlanId(UUID.fromString((String) body.get("planId")));
        s.setEstado((String) body.getOrDefault("estado","ACTIVA"));
        s.setInicio(java.time.Instant.now());
        return subs.save(s);
    }

    @GetMapping("/metrics")
    public Map<String,Object> metrics() {
        long total = tenants.count();
        long active = tenants.findAll().stream().filter(t -> "ACTIVO".equals(t.getEstado())).count();
        return Map.of("tenantsTotal", total, "tenantsActivos", active, "mrr", active * 1999.0);
    }
}
