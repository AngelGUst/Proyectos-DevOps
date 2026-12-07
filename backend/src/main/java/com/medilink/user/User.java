package com.medilink.user;

import com.medilink.common.Role;
import com.medilink.tenant.Tenant;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "usuario", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id","correo"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String correo;

    @Column(nullable = false)
    @JsonIgnore
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role rol;

    private String cedula;
    @Builder.Default
    private boolean twoFaEnabled = false;
    @JsonIgnore
    private String twoFaSecret;
    @Builder.Default
    private int failedAttempts = 0;
    private Instant lockedUntil;
    @Builder.Default
    private boolean activo = true;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
