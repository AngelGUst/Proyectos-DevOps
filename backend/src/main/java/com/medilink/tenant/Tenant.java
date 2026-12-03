package com.medilink.tenant;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenant")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nombre;

    @Column(unique = true)
    private String rfc;

    private String logoUrl;
    private String plan; // BASICO, PROFESIONAL, EMPRESARIAL
    @Column(columnDefinition = "text")
    private String modulosActivos; // csv

    @Column(nullable = false)
    private String estado; // ACTIVO, SUSPENDIDO

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
