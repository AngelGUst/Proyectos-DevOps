package com.medilink.audit;

import com.medilink.config.TenantContext;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/audit")
public class AuditController {
    private final AuditLogRepository repo;
    public AuditController(AuditLogRepository r) { this.repo = r; }

    @GetMapping
    public List<AuditLog> list(@RequestParam(required=false) UUID usuarioId) {
        return repo.filtrar(TenantContext.get(), usuarioId);
    }
}
