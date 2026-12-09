package com.medilink.tenant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClinicaRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 150) String nombre,
        @Size(max = 13, message = "El RFC tiene máximo 13 caracteres") String rfc,
        @Pattern(regexp = "BASICO|PROFESIONAL|EMPRESARIAL", message = "Plan no válido") String plan,
        @Size(max = 500) String modulosActivos,
        @Pattern(regexp = "ACTIVO|SUSPENDIDO", message = "Estado no válido") String estado,
        @Size(max = 300) String logoUrl) {
}
