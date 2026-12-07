package com.medilink.tenant;

import com.medilink.security.Acceso;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/tenants")
public class TenantController {
    private final TenantRepository repo;
    private final SucursalRepository sucursales;
    private final Acceso acceso;
    public TenantController(TenantRepository r, SucursalRepository s, Acceso a) { this.repo = r; this.sucursales = s; this.acceso = a; }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<Tenant> list() { return repo.findAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public ResponseEntity<Tenant> get(@PathVariable UUID id) {
        acceso.exigirTenant(id);
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Tenant create(@Valid @RequestBody ClinicaRequest t) {
        return repo.save(Tenant.builder()
                .nombre(t.nombre())
                .rfc(t.rfc())
                .plan(t.plan() != null ? t.plan() : "BASICO")
                .modulosActivos(t.modulosActivos())
                .estado(t.estado() != null ? t.estado() : "ACTIVO")
                .logoUrl(t.logoUrl())
                .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Tenant> update(@PathVariable UUID id, @Valid @RequestBody ClinicaRequest t) {
        return repo.findById(id).map(existing -> {
            existing.setNombre(t.nombre());
            existing.setPlan(t.plan());
            existing.setModulosActivos(t.modulosActivos());
            existing.setEstado(t.estado());
            existing.setLogoUrl(t.logoUrl());
            return ResponseEntity.ok(repo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/sucursales")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public List<Sucursal> sucursales(@PathVariable UUID id) {
        acceso.exigirTenant(id);
        return sucursales.findByTenantId(id);
    }

    @PostMapping("/{id}/sucursales")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public Sucursal addSucursal(@PathVariable UUID id, @Valid @RequestBody SucursalRequest s) {
        acceso.exigirTenant(id);
        return sucursales.save(Sucursal.builder().tenantId(id).nombre(s.nombre()).direccion(s.direccion()).build());
    }
}
