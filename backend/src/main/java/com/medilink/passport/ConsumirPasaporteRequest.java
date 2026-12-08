package com.medilink.passport;

import jakarta.validation.constraints.*;

/** La clínica destino y quien consume salen del token. */
public record ConsumirPasaporteRequest(@NotBlank @Pattern(regexp = "\\d{8}") String codigo) {}
