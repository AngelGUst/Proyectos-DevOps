package com.medilink.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, UUID> {
    Optional<Suscripcion> findByTenantId(UUID tenantId);
    boolean existsByPlanId(UUID planId);
}
