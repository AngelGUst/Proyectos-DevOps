package com.medilink;

import com.medilink.common.Role;
import com.medilink.config.SecurityConfig;
import com.medilink.security.Acceso;
import com.medilink.security.JwtService;
import com.medilink.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

/** Base de las pruebas web: seguridad real con tokens firmados por JwtService. */
@Import({SecurityConfig.class, JwtService.class, Acceso.class})
public abstract class PruebaWeb {
    protected static final UUID TENANT_A = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    protected static final UUID TENANT_B = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000002");
    protected static final UUID USUARIO = UUID.fromString("cccccccc-0000-0000-0000-000000000003");

    @Autowired protected MockMvc mvc;
    @Autowired protected JwtService jwt;
    @MockBean protected UserRepository userRepository;

    protected String token(Role rol, UUID tenant, String email) {
        return "Bearer " + jwt.generate(USUARIO, tenant, rol.name(), email);
    }

    protected String token(Role rol) {
        return token(rol, TENANT_A, "usuario@clinica.mx");
    }
}
