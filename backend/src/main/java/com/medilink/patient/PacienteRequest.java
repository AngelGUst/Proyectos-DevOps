package com.medilink.patient;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Datos de alta y edición de un paciente. Los formularios mandan '' en los opcionales: los patrones aceptan ^$. */
public record PacienteRequest(
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 100) String apellidoPaterno,
        @Size(max = 100) String apellidoMaterno,
        @Pattern(regexp = "^$|^[A-Z][AEIOUX][A-Z]{2}\\d{6}[HM][A-Z]{5}[A-Z0-9]\\d$", message = "CURP inválida") String curp,
        @Past LocalDate fechaNacimiento,
        @Pattern(regexp = "^$|^[MFX]$") String sexo,
        @Pattern(regexp = "^$|^\\+?[0-9 ]{7,15}$") String telefono,
        @Email @Size(max = 200) String correo,
        @Size(max = 300) String direccion,
        @Pattern(regexp = "^$|^(A|B|AB|O)[+-]$") String tipoSangre,
        @Size(max = 1000) String alergias,
        @Size(max = 1000) String medicamentosActuales) {}
