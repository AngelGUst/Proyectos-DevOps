package com.medilink.tenant;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SucursalRepository extends JpaRepository<Sucursal, UUID> {
    List<Sucursal> findByTenantId(UUID tenantId);
}
