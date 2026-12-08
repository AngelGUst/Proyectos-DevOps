package com.medilink.auth;

import jakarta.validation.Valid;
import com.medilink.common.Role;
import com.medilink.config.TenantContext;
import com.medilink.security.JwtService;
import com.medilink.tenant.Tenant;
import com.medilink.tenant.TenantRepository;
import com.medilink.user.User;
import com.medilink.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserRepository users;
    private final TenantRepository tenants;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UserRepository u, TenantRepository t, PasswordEncoder e, JwtService j) {
        this.users = u; this.tenants = t; this.encoder = e; this.jwt = j;
    }

    @PostMapping("/register-tenant")
    public ResponseEntity<?> registerTenant(@Valid @RequestBody RegistroClinicaRequest body) {
        String nombre = body.nombreClinica();
        String rfc = body.rfc();
        String adminNombre = body.adminNombre();
        String email = body.email();
        String password = body.password();

        Tenant tenant = Tenant.builder().nombre(nombre).rfc(rfc).plan("BASICO")
                .modulosActivos("ECE,PASAPORTE,AUDITORIA").estado("ACTIVO").build();
        tenants.save(tenant);

        User admin = User.builder()
                .tenantId(tenant.getId())
                .nombre(adminNombre)
                .correo(email)
                .passwordHash(encoder.encode(password))
                .rol(Role.ADMIN_CLINICA)
                .activo(true)
                .build();
        users.save(admin);

        String token = jwt.generate(admin.getId(), tenant.getId(), admin.getRol().name(), admin.getCorreo());
        return ResponseEntity.ok(Map.of("token", token, "tenantId", tenant.getId(), "userId", admin.getId(), "rol", admin.getRol().name()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body) {
        String email = body.email();
        String password = body.password();
        String tenantIdStr = body.tenantId();

        User user = null;
        if (tenantIdStr != null && !tenantIdStr.isBlank()) {
            user = users.findByCorreoAndTenantId(email, UUID.fromString(tenantIdStr)).orElse(null);
        } else {
            List<User> encontrados = users.findAllByCorreo(email);
            if (encontrados.size() > 1) {
                // Mismo correo en varias clínicas. Solo cuentan las cuentas activas cuya contraseña coincide,
                // para no revelar a terceros en qué clínicas está registrado un correo.
                List<User> validos = encontrados.stream()
                        .filter(u -> u.isActivo() && encoder.matches(password, u.getPasswordHash()))
                        .toList();
                if (validos.isEmpty()) return ResponseEntity.status(401).body(Map.of("error","Credenciales inválidas"));
                encontrados = validos;
            }
            if (encontrados.size() > 1) {
                List<Map<String, Object>> clinicas = encontrados.stream()
                        .map(u -> tenants.findById(u.getTenantId())
                                .map(t -> Map.<String, Object>of("id", t.getId(), "nombre", t.getNombre()))
                                .orElse(null))
                        .filter(Objects::nonNull)
                        .toList();
                return ResponseEntity.status(409).body(Map.of("error", "Tu correo está en varias clínicas. Elige a cuál quieres entrar.", "clinicas", clinicas));
            }
            user = encontrados.isEmpty() ? null : encontrados.get(0);
        }
        if (user == null || !user.isActivo()) return ResponseEntity.status(401).body(Map.of("error","Credenciales inválidas"));
        boolean clinicaActiva = tenants.findById(user.getTenantId()).map(t -> "ACTIVO".equals(t.getEstado())).orElse(false);
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(java.time.Instant.now()))
            return ResponseEntity.status(423).body(Map.of("error","Cuenta bloqueada"));
        if (!encoder.matches(password, user.getPasswordHash())) {
            user.setFailedAttempts(user.getFailedAttempts()+1);
            if (user.getFailedAttempts() >= 5) user.setLockedUntil(java.time.Instant.now().plusSeconds(900));
            users.save(user);
            return ResponseEntity.status(401).body(Map.of("error","Credenciales inválidas"));
        }
        if (!clinicaActiva) return ResponseEntity.status(403).body(Map.of("error","La clínica está suspendida. Contacta al administrador de la plataforma."));
        user.setFailedAttempts(0);
        users.save(user);

        UUID tenantId = user.getTenantId();
        String token = jwt.generate(user.getId(), tenantId, user.getRol().name(), user.getCorreo());
        return ResponseEntity.ok(Map.of("token", token, "tenantId", tenantId, "userId", user.getId(), "rol", user.getRol().name(), "nombre", user.getNombre()));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(org.springframework.security.core.Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).build();
        UUID userId = (UUID) auth.getPrincipal();
        User u = users.findById(userId).orElse(null);
        if (u == null) return ResponseEntity.status(404).build();
        return ResponseEntity.ok(Map.of("id", u.getId(), "nombre", u.getNombre(), "correo", u.getCorreo(), "rol", u.getRol().name(), "tenantId", u.getTenantId()));
    }
}
