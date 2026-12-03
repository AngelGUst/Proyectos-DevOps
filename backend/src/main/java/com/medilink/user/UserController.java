package com.medilink.user;

import com.medilink.common.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    public UserController(UserRepository r, PasswordEncoder e) { this.repo = r; this.encoder = e; }

    @GetMapping
    public List<User> list() {
        UUID tenantId = com.medilink.config.TenantContext.get();
        if (tenantId == null) return repo.findAll();
        return repo.findByTenantId(tenantId);
    }

    @PostMapping
    public User create(@RequestBody Map<String,Object> body) {
        UUID tenantId = com.medilink.config.TenantContext.get();
        User u = User.builder()
            .tenantId(tenantId)
            .nombre((String) body.get("nombre"))
            .correo((String) body.get("correo"))
            .passwordHash(encoder.encode((String) body.getOrDefault("password","ChangeMe123!")))
            .rol(Role.valueOf((String) body.getOrDefault("rol","MEDICO")))
            .cedula((String) body.get("cedula"))
            .activo(true)
            .build();
        return repo.save(u);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable UUID id, @RequestBody Map<String,Object> body) {
        return repo.findById(id).map(u -> {
            if (body.containsKey("nombre")) u.setNombre((String) body.get("nombre"));
            if (body.containsKey("rol")) u.setRol(Role.valueOf((String) body.get("rol")));
            if (body.containsKey("activo")) u.setActivo((Boolean) body.get("activo"));
            if (body.containsKey("cedula")) u.setCedula((String) body.get("cedula"));
            return ResponseEntity.ok(repo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        return repo.findById(id).map(u -> { u.setActivo(false); repo.save(u); return ResponseEntity.noContent().build(); })
                .orElse(ResponseEntity.notFound().build());
    }
}
