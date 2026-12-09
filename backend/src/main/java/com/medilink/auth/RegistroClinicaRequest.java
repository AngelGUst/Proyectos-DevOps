package com.medilink.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroClinicaRequest(
        @NotBlank(message = "El nombre de la clínica es obligatorio") @Size(max = 150) String nombreClinica,
        @Size(max = 13, message = "El RFC tiene máximo 13 caracteres") String rfc,
        @NotBlank(message = "El nombre del administrador es obligatorio") @Size(max = 120) String adminNombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") @Size(max = 120) String email,
        @NotBlank(message = "La contraseña es obligatoria") @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres") String password) {
}
