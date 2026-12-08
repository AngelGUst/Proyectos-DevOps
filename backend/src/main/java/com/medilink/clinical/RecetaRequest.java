package com.medilink.clinical;

import jakarta.validation.constraints.*;
import java.util.UUID;

/** Quien emite la receta sale del token. */
public record RecetaRequest(@NotNull UUID notaId, @NotBlank @Size(max = 4000) String medicamentos) {}
