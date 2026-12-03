package com.medilink.passport;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pasaporte")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Pasaporte {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_origen", nullable = false)
    private UUID tenantOrigen;

    @Column(name = "tenant_destino")
    private UUID tenantDestino;

    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    @Column(name = "codigo_hash", nullable = false)
    private String codigoHash; // hashed one-time code

    @Column(nullable = false)
    private String estado; // GENERADO, CONSUMIDO, CONFIRMADO, RECHAZADO, REVOCADO, EXPIRADO, INVALIDO

    @Column(nullable = false)
    private Instant expiraEn;

    private Instant consumidoEn;
    private Instant confirmadoEn;
    private UUID consumidoPorUsuario;

    @Column(columnDefinition = "text")
    private String payloadFhir; // copied expediente snapshot

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
