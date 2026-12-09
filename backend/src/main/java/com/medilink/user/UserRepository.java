package com.medilink.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByCorreoAndTenantId(String correo, UUID tenantId);
    Optional<User> findByCorreo(String correo);
    List<User> findAllByCorreo(String correo);
    List<User> findByTenantId(UUID tenantId);
}
