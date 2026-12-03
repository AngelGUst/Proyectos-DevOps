package com.medilink.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.*;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    @Query("select a from AuditLog a where (:tenantId is null or a.tenantId = :tenantId) and (:usuarioId is null or a.usuarioId = :usuarioId) order by a.timestamp desc")
    List<AuditLog> filtrar(UUID tenantId, UUID usuarioId);
}
