package com.medilink.clinical;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface RecetaRepository extends JpaRepository<Receta, UUID> {
    List<Receta> findByTenantId(UUID tenantId);
    Optional<Receta> findByFolio(String folio);
}
