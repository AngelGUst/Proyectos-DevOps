package com.medilink.clinical;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DiagnosticoRepository extends JpaRepository<Diagnostico, UUID> {
    List<Diagnostico> findByTenantIdAndNotaId(UUID tenantId, UUID notaId);
}
