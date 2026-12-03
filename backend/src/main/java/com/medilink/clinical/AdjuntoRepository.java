package com.medilink.clinical;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AdjuntoRepository extends JpaRepository<Adjunto, UUID> {
    List<Adjunto> findByTenantIdAndNotaId(UUID tenantId, UUID notaId);
}
