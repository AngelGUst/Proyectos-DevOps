package com.medilink.consent;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record ConsentimientoRequest(
        @NotNull UUID pacienteId,
        @NotBlank @Pattern(regexp = "TRATAMIENTO|INTERCAMBIO|INVESTIGACION") String tipo,
        @Size(max = 20) String versionAviso) {}
