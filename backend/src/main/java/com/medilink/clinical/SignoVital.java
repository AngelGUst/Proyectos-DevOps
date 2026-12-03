package com.medilink.clinical;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "signo_vital")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SignoVital {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "expediente_id", nullable = false)
    private UUID expedienteId;

    @Column(name = "nota_id")
    private UUID notaId;

    private Double temperatura;
    private Integer presionSistolica;
    private Integer presionDiastolica;
    private Integer frecuenciaCardiaca;
    private Integer frecuenciaRespiratoria;
    @Column(name = "saturacion_o2")
    private Double saturacionO2;
    private Double peso;
    private Double talla;
    private Double imc;

    @Builder.Default
    @Column(nullable = false)
    private Instant tomadoEn = Instant.now();

    @Column(name = "tomado_por", nullable = false)
    private UUID tomadoPor;
}

@Entity
@Table(name = "diagnostico")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class Diagnostico {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "nota_id", nullable = false)
    private UUID notaId;

    private String codigoCie10;
    private String codigoSnomed;
    private String descripcion;
    private String tipo; // PRINCIPAL, SECUNDARIO
}

@Entity
@Table(name = "receta")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class Receta {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "nota_id", nullable = false)
    private UUID notaId;

    @Column(unique = true)
    private String folio;

    @Column(columnDefinition = "text")
    private String medicamentos; // json

    private Instant vigencia;
    private UUID emitidoPor;
    @Builder.Default
    private boolean activo = true;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}

@Entity
@Table(name = "adjunto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class Adjunto {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "nota_id")
    private UUID notaId;

    private String tipo;
    private String nombreArchivo;
    private String rutaCifrada;
    private String hashIntegridad;
    private Long tamanio;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
