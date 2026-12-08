package com.medilink.passport;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** La clínica de origen y el autor salen del token y del paciente. */
public record GenerarPasaporteRequest(@NotNull UUID pacienteId) {}
