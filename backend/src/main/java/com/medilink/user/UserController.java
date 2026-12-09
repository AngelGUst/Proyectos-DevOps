package com.medilink.user;

import com.medilink.common.Role;
import com.medilink.security.Acceso;
import com.medilink.tenant.TenantRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/users")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA')")
public class UserController {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final Acceso acceso;
    private final TenantRepository tenants;
    public UserController(UserRepository r, PasswordEncoder e, Acceso a, TenantRepository t) {
        this.repo = r; this.encoder = e; this.acceso = a; this.tenants = t;
    }

    @GetMapping
    public List<User> list() {
        if (acceso.esSuperAdmin()) return repo.findAll();
        return repo.findByTenantId(acceso.tenant());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody UsuarioRequest body) {
        exigirPuedeAsignar(body.rol());
        UUID tenantId = acceso.tenant();
        if (acceso.esSuperAdmin() && body.tenantId() != null) {
            if (!tenants.existsById(body.tenantId())) {
                return ResponseEntity.badRequest().body(Map.of("error", "La clínica no existe"));
            }
            tenantId = body.tenantId();
        }
        User u = User.builder()
            .tenantId(tenantId)
            .nombre(body.nombre())
            .correo(body.correo())
            .passwordHash(encoder.encode(body.password()))
            .rol(body.rol())
            .cedula(body.cedula())
            .activo(true)
            .build();
        return ResponseEntity.ok(repo.save(u));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable UUID id, @Valid @RequestBody UsuarioUpdateRequest body) {
        return repo.findById(id).map(u -> {
            acceso.exigirTenant(u.getTenantId());
            if (body.nombre() != null) u.setNombre(body.nombre());
            if (body.rol() != null) { exigirPuedeAsignar(body.rol()); u.setRol(body.rol()); }
            if (Boolean.FALSE.equals(body.activo()) && u.getId().equals(acceso.usuarioId())) {
                throw new IllegalArgumentException("No puedes desactivar tu propia cuenta");
            }
            if (body.activo() != null) u.setActivo(body.activo());
            if (body.cedula() != null) u.setCedula(body.cedula());
            if (body.password() != null) {
                u.setPasswordHash(encoder.encode(body.password()));
                u.setFailedAttempts(0);
                u.setLockedUntil(null);
            }
            return ResponseEntity.ok(repo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        if (id.equals(acceso.usuarioId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "No puedes desactivar tu propia cuenta"));
        }
        return repo.findById(id).map(u -> {
            acceso.exigirTenant(u.getTenantId());
            u.setActivo(false); repo.save(u); return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    private void exigirPuedeAsignar(Role rol) {
        if (rol == Role.SUPER_ADMIN && !acceso.esSuperAdmin()) {
            throw new AccessDeniedException("Solo un superadministrador asigna ese rol");
        }
    }
}
