package com.medilink.consent;

import com.medilink.config.TenantContext;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/consents")
public class ConsentController {
    private final ConsentimientoRepository repo;
    public ConsentController(ConsentimientoRepository r) { this.repo = r; }

    @GetMapping
    public List<Consentimiento> list(@RequestParam UUID pacienteId) {
        return repo.findByTenantIdAndPacienteId(TenantContext.get(), pacienteId);
    }

    @PostMapping
    public Consentimiento create(@RequestBody Consentimiento c) {
        c.setTenantId(TenantContext.get());
        if (c.getFechaAceptacion() == null) c.setFechaAceptacion(java.time.Instant.now());
        return repo.save(c);
    }
}
