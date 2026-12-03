package com.medilink.consent;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "consentimiento")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Consentimiento {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    private String tipo; // TRATAMIENTO, INTERCAMBIO, INVESTIGACION
    private String versionAviso;
    private Instant fechaAceptacion;
    @Builder.Default
    private boolean activo = true;
}
