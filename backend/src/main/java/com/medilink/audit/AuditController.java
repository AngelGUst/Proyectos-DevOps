package com.medilink.audit;

import com.medilink.config.TenantContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/audit")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_CLINICA','AUDITOR')")
public class AuditController {
    private final AuditLogRepository repo;
    public AuditController(AuditLogRepository r) { this.repo = r; }

    @GetMapping
    public List<AuditLog> list(@RequestParam(required=false) UUID usuarioId) {
        return repo.filtrar(TenantContext.get(), usuarioId);
    }
}
