package com.medilink.clinical;

import jakarta.validation.constraints.*;
import java.util.UUID;

/** Quien toma los signos sale del token. Los números vacíos del formulario llegan como null. */
public record SignoRequest(
        @NotNull UUID expedienteId,
        UUID notaId,
        @DecimalMin("30") @DecimalMax("45") Double temperatura,
        @Min(50) @Max(260) Integer presionSistolica,
        @Min(30) @Max(160) Integer presionDiastolica,
        @Min(20) @Max(250) Integer frecuenciaCardiaca,
        @Min(5) @Max(80) Integer frecuenciaRespiratoria,
        @DecimalMin("50") @DecimalMax("100") Double saturacionO2,
        @DecimalMin("0.5") @DecimalMax("400") Double peso,
        @DecimalMin("30") @DecimalMax("250") Double talla) {}
