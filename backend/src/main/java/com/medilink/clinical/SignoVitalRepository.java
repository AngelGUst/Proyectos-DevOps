package com.medilink.clinical;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface SignoVitalRepository extends JpaRepository<SignoVital, UUID> {
    List<SignoVital> findByTenantIdAndExpedienteIdOrderByTomadoEnDesc(UUID tenantId, UUID expedienteId);
}
