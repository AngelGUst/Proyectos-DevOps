package com.medilink.patient;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.*;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    List<Patient> findByTenantId(UUID tenantId);
    Optional<Patient> findFirstByTenantIdAndCorreoIgnoreCase(UUID tenantId, String correo);
    @Query("select p from Patient p where p.tenantId = :tenantId and (lower(p.nombre) like lower(concat('%',:q,'%')) or p.curp = :q)")
    List<Patient> search(UUID tenantId, String q);
}
