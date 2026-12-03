package com.medilink.admin;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "plan_suscripcion")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String nombre;
    private int maxMedicos;
    private String modulos; // csv
    private Double precioMensual;
}

@Entity
@Table(name = "suscripcion_tenant")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class Suscripcion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "plan_id")
    private UUID planId;

    private String estado; // ACTIVA, SUSPENDIDA, CANCELADA
    private Instant inicio;
    private Instant fin;
    private Double consumoMensual;
}
