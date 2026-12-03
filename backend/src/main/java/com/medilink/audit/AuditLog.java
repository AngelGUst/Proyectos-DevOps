package com.medilink.audit;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bitacora_auditoria")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(nullable = false)
    private String accion; // CREATE, READ, UPDATE, DELETE, EXPORT, LOGIN...

    @Column(nullable = false)
    private String recurso; // Patient, NotaClinica, Pasaporte...

    private String recursoId;
    private String ip;
    private String userAgent;

    @Column(columnDefinition = "text")
    private String detalle;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant timestamp = Instant.now();
}
