package com.medilink.security;

import com.medilink.common.Role;
import com.medilink.config.TenantContext;
import com.medilink.patient.Patient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/** Datos del usuario de la sesión y comprobaciones de pertenencia a la clínica. */
@Component("acceso")
public class Acceso {

    private Authentication auth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private String dato(String clave) {
        Authentication a = auth();
        if (a != null && a.getDetails() instanceof Map<?, ?> datos && datos.get(clave) instanceof String valor) {
            return valor;
        }
        return null;
    }

    public UUID usuarioId() {
        Authentication a = auth();
        return a != null && a.getPrincipal() instanceof UUID id ? id : null;
    }

    public UUID tenant() {
        return TenantContext.get();
    }

    public String correo() {
        return dato("email");
    }

    public String rol() {
        return dato("role");
    }

    public boolean esSuperAdmin() {
        return Role.SUPER_ADMIN.name().equals(rol());
    }

    /** Solo el SUPER_ADMIN puede tocar recursos de otra clínica. */
    public void exigirTenant(UUID tenantRecurso) {
        if (esSuperAdmin()) return;
        if (tenantRecurso == null || !tenantRecurso.equals(tenant())) {
            throw new AccessDeniedException("Recurso de otra clínica");
        }
    }

    /** Un PACIENTE solo accede a su propio registro (mismo correo). Los demás roles, a los de su clínica. */
    public void exigirPacientePropio(Patient p) {
        if (Role.PACIENTE.name().equals(rol())) {
            String correo = dato("email");
            boolean propio = correo != null && p.getCorreo() != null
                    && p.getCorreo().equalsIgnoreCase(correo) && p.getTenantId().equals(tenant());
            if (!propio) throw new AccessDeniedException("Expediente de otro paciente");
            return;
        }
        exigirTenant(p.getTenantId());
    }
}
