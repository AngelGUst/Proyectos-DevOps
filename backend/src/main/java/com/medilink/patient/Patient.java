package com.medilink.patient;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "paciente")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(unique = true)
    private String curp;

    @Column(nullable = false)
    private String nombre;

    private String apellidoPaterno;
    private String apellidoMaterno;
    private LocalDate fechaNacimiento;
    private String sexo;
    private String telefono;
    private String correo;
    private String direccion;
    private String tipoSangre;
    private String alergias; // csv/text
    private String medicamentosActuales;

    @Column(name = "consentimiento_id")
    private UUID consentimientoId;

    @Builder.Default
    private boolean activo = true;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
