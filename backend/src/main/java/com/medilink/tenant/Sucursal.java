package com.medilink.tenant;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "sucursal")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Sucursal {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private String nombre;

    private String direccion;
}
