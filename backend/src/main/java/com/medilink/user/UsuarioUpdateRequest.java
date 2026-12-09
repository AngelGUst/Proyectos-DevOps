package com.medilink.user;

import com.medilink.common.Role;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        @Size(min = 1, max = 120) @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar vacío") String nombre,
        Role rol,
        Boolean activo,
        @Size(max = 20) String cedula,
        @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres") String password) {
}
