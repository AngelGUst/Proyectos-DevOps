package com.medilink.auth;

import com.medilink.PruebaWeb;
import com.medilink.tenant.TenantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest extends PruebaWeb {

    @MockBean TenantRepository tenantRepository;

    private org.springframework.test.web.servlet.ResultActions enviar(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void login_sinCorreo_400() throws Exception {
        enviar("/auth/login", "{\"password\":\"x\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    void login_correoInvalido_400() throws Exception {
        enviar("/auth/login", "{\"email\":\"no-es-correo\",\"password\":\"x\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void registro_passwordCorta_400() throws Exception {
        enviar("/auth/register-tenant", "{\"nombreClinica\":\"Clinica\",\"adminNombre\":\"Ana\",\"email\":\"ana@clinica.mx\",\"password\":\"123\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.password").exists());
    }

    @Test
    void login_tenantIdMalFormado_400() throws Exception {
        enviar("/auth/login", "{\"email\":\"ana@clinica.mx\",\"password\":\"x\",\"tenantId\":\"abc\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Datos inválidos"));
    }
}
