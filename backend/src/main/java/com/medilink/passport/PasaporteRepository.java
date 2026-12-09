package com.medilink.passport;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface PasaporteRepository extends JpaRepository<Pasaporte, UUID> {
    List<Pasaporte> findByPacienteId(UUID pacienteId);
    List<Pasaporte> findByTenantOrigen(UUID tenantId);
    long countByTenantOrigen(UUID tenantId);
    Optional<Pasaporte> findByCodigoHash(String codigoHash);
}
