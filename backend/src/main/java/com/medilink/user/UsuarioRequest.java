package com.medilink.user;

import com.medilink.common.Role;
import jakarta.validation.constraints.*;

public record UsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") @Size(max = 120) String correo,
        @NotBlank(message = "La contraseña es obligatoria") @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres") String password,
        @NotNull(message = "El rol es obligatorio") Role rol,
        @Size(max = 20) String cedula,
        /** Solo lo usa el SUPER_ADMIN para crear usuarios en otra clínica; para los demás se ignora. */
        java.util.UUID tenantId) {
}
