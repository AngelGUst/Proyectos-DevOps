package com.medilink.clinical;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "nota_clinica")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotaClinica {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "expediente_id", nullable = false)
    private UUID expedienteId;

    @Builder.Default
    @Column(name = "version", nullable = false)
    private int version = 1;

    @Column(name = "version_previa_id")
    private UUID versionPreviaId;

    @Column(name = "autor_id", nullable = false)
    private UUID autorId;

    private String motivoConsulta;
    @Column(columnDefinition = "text")
    private String antecedentes;
    @Column(columnDefinition = "text")
    private String exploracion;
    @Column(columnDefinition = "text")
    private String diagnostico;
    @Column(columnDefinition = "text")
    private String plan;
    @Column(columnDefinition = "text")
    private String tratamiento;

    @Builder.Default
    private boolean firmada = false;
    private Instant firmadaEn;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true; // baja logica
    private String motivoBaja;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
