package com.medilink.clinical;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface NotaClinicaRepository extends JpaRepository<NotaClinica, UUID> {
    long countByTenantId(UUID tenantId);
    List<NotaClinica> findByTenantIdAndExpedienteIdOrderByVersionDesc(UUID tenantId, UUID expedienteId);
    Optional<NotaClinica> findTopByTenantIdAndExpedienteIdOrderByVersionDesc(UUID tenantId, UUID expedienteId);
}
