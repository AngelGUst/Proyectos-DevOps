package com.medilink.consent;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ConsentimientoRepository extends JpaRepository<Consentimiento, UUID> {
    List<Consentimiento> findByTenantIdAndPacienteId(UUID tenantId, UUID pacienteId);
}
