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
    private static final UUID PLATAFORMA = UUID.fromString("00000000-0000-0000-0000-000000000001");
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
            if (PLATAFORMA.equals(id) && "SUSPENDIDO".equals(t.estado())) {
                throw new IllegalArgumentException("La clínica de la plataforma no se puede suspender");
            }
            existing.setNombre(t.nombre());
            existing.setRfc(t.rfc() == null || t.rfc().isBlank() ? null : t.rfc());
            existing.setPlan(t.plan());
            existing.setModulosActivos(t.modulosActivos());
            existing.setEstado(t.estado());
            existing.setLogoUrl(t.logoUrl());
            return ResponseEntity.ok(repo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Baja lógica: la clínica queda SUSPENDIDA y sus usuarios ya no pueden iniciar sesión. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> suspend(@PathVariable UUID id) {
        if (PLATAFORMA.equals(id)) {
            return ResponseEntity.badRequest().body(Map.of("error", "La clínica de la plataforma no se puede suspender"));
        }
        return repo.findById(id).map(t -> {
            t.setEstado("SUSPENDIDO");
            repo.save(t);
            return ResponseEntity.noContent().build();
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

    @PutMapping("/{id}/sucursales/{sucursalId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public ResponseEntity<Sucursal> updateSucursal(@PathVariable UUID id, @PathVariable UUID sucursalId,
                                                   @Valid @RequestBody SucursalRequest s) {
        acceso.exigirTenant(id);
        return sucursales.findById(sucursalId).filter(x -> id.equals(x.getTenantId())).map(x -> {
            x.setNombre(s.nombre());
            x.setDireccion(s.direccion());
            return ResponseEntity.ok(sucursales.save(x));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/sucursales/{sucursalId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
    public ResponseEntity<?> deleteSucursal(@PathVariable UUID id, @PathVariable UUID sucursalId) {
        acceso.exigirTenant(id);
        return sucursales.findById(sucursalId).filter(x -> id.equals(x.getTenantId())).map(x -> {
            sucursales.delete(x);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
