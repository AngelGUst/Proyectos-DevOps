package com.medilink.clinical;

import jakarta.validation.constraints.*;
import java.util.UUID;

/** El autor sale del token; si el body trae autorId se ignora. */
public record NotaRequest(
        @NotNull UUID expedienteId,
        @NotBlank @Size(max = 2000) String motivoConsulta,
        @Size(max = 4000) String antecedentes,
        @Size(max = 4000) String exploracion,
        @Size(max = 2000) String diagnostico,
        @Size(max = 4000) String plan,
        @Size(max = 4000) String tratamiento) {}
