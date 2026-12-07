package com.medilink.admin;

import jakarta.validation.constraints.*;

public record PlanRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
        @Min(value = 0, message = "No puede ser negativo") @Max(10000) int maxMedicos,
        @Size(max = 500) String modulos,
        @PositiveOrZero(message = "No puede ser negativo") Double precioMensual) {
}
