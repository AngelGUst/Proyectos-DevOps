package com.medilink.admin;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record SuscripcionRequest(
        @NotNull(message = "El plan es obligatorio") UUID planId,
        @Pattern(regexp = "ACTIVA|SUSPENDIDA|CANCELADA", message = "Estado no válido") String estado) {
}
