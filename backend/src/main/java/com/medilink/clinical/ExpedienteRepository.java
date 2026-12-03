package com.medilink.clinical;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ExpedienteRepository extends JpaRepository<Expediente, UUID> {
    Optional<Expediente> findByTenantIdAndPacienteId(UUID tenantId, UUID pacienteId);
    List<Expediente> findByTenantId(UUID tenantId);
}
