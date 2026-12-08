package com.medilink.clinical;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record DiagnosticoRequest(
        @NotNull UUID notaId,
        @Size(max = 10) String codigoCie10,
        @Size(max = 20) String codigoSnomed,
        @NotBlank @Size(max = 500) String descripcion,
        @Pattern(regexp = "PRINCIPAL|SECUNDARIO") String tipo) {}
