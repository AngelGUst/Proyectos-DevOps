package com.medilink.tenant;

import com.medilink.config.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

import java.util.UUID;

@RestController
@RequestMapping("/tenants")
public class TenantController {
    private final TenantRepository repo;
    private final SucursalRepository sucursales;
    public TenantController(TenantRepository r, SucursalRepository s) { this.repo = r; this.sucursales = s; }

    @GetMapping
    public List<Tenant> list() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Tenant> get(@PathVariable UUID id) { return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }

    @PostMapping
    public Tenant create(@RequestBody Tenant t) { return repo.save(t); }

    @PutMapping("/{id}")
    public ResponseEntity<Tenant> update(@PathVariable UUID id, @RequestBody Tenant t) {
        return repo.findById(id).map(existing -> {
            existing.setNombre(t.getNombre());
            existing.setPlan(t.getPlan());
            existing.setModulosActivos(t.getModulosActivos());
            existing.setEstado(t.getEstado());
            existing.setLogoUrl(t.getLogoUrl());
            return ResponseEntity.ok(repo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/sucursales")
    public List<Sucursal> sucursales(@PathVariable UUID id) { return sucursales.findByTenantId(id); }

    @PostMapping("/{id}/sucursales")
    public Sucursal addSucursal(@PathVariable UUID id, @RequestBody Sucursal s) {
        s.setTenantId(id);
        return sucursales.save(s);
    }
}
