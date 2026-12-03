package com.medilink.clinical;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "expediente")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Expediente {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant fechaApertura = Instant.now();

    private Instant fechaCierre;
    private boolean activo = true;
}
