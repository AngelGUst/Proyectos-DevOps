package com.medilink.user;

import com.medilink.common.Role;
import com.medilink.security.Acceso;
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
    public UserController(UserRepository r, PasswordEncoder e, Acceso a) { this.repo = r; this.encoder = e; this.acceso = a; }

    @GetMapping
    public List<User> list() {
        if (acceso.esSuperAdmin()) return repo.findAll();
        return repo.findByTenantId(acceso.tenant());
    }

    @PostMapping
    public User create(@Valid @RequestBody UsuarioRequest body) {
        exigirPuedeAsignar(body.rol());
        User u = User.builder()
            .tenantId(acceso.tenant())
            .nombre(body.nombre())
            .correo(body.correo())
            .passwordHash(encoder.encode(body.password()))
            .rol(body.rol())
            .cedula(body.cedula())
            .activo(true)
            .build();
        return repo.save(u);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable UUID id, @Valid @RequestBody UsuarioUpdateRequest body) {
        return repo.findById(id).map(u -> {
            acceso.exigirTenant(u.getTenantId());
            if (body.nombre() != null) u.setNombre(body.nombre());
            if (body.rol() != null) { exigirPuedeAsignar(body.rol()); u.setRol(body.rol()); }
            if (body.activo() != null) u.setActivo(body.activo());
            if (body.cedula() != null) u.setCedula(body.cedula());
            return ResponseEntity.ok(repo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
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
