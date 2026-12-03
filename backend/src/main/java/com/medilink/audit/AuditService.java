package com.medilink.audit;

import com.medilink.config.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.util.UUID;

@Service
public class AuditService {
    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) { this.repo = repo; }

    public void log(UUID usuarioId, String accion, String recurso, String recursoId, String detalle) {
        UUID tenantId = TenantContext.get();
        String ip = null;
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                ip = req.getHeader("X-Forwarded-For");
                if (ip == null) ip = req.getRemoteAddr();
            }
        } catch (Exception ignored) {}
        AuditLog a = AuditLog.builder()
                .tenantId(tenantId)
                .usuarioId(usuarioId)
                .accion(accion)
                .recurso(recurso)
                .recursoId(recursoId)
                .ip(ip)
                .detalle(detalle)
                .build();
        repo.save(a);
    }
}
