package com.mootcourtclub.web.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityConfigTest.DummyEndpoints.class)
@Import({SecurityConfig.class, MessageConfig.class, SecurityConfigTest.DummyEndpoints.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @RestController
    static class DummyEndpoints {
        @GetMapping({"/", "/ve-chung-toi", "/ban-chu-nhiem", "/thanh-tuu", "/lien-he",
                "/tin-tuc", "/tin-tuc/bai-viet", "/danh-muc/ky-nang", "/the/moot-court", "/admin/login"})
        public String publicEndpoint() {
            return "ok";
        }

        @GetMapping({"/admin", "/admin/articles", "/api/admin/media"})
        public String adminEndpoint() {
            return "admin-ok";
        }
    }

    @Test
    void publicRoutesAndStaticResources_shouldBeAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/tin-tuc/bai-viet")).andExpect(status().isOk());
        mockMvc.perform(get("/danh-muc/ky-nang")).andExpect(status().isOk());
        mockMvc.perform(get("/the/moot-court")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/login")).andExpect(status().isOk());
        mockMvc.perform(get("/css/global.css")).andExpect(status().isOk());
    }

    @Test
    void adminViewRoutes_shouldRedirectToLoginWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));

        mockMvc.perform(get("/admin/articles"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    void adminApiRoutes_shouldReturnJson401WhenUnauthenticatedAnd403WhenWrongRole() throws Exception {
        mockMvc.perform(get("/api/admin/media"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.errorCode").value("E012"));

        mockMvc.perform(get("/api/admin/media").with(user("guest").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.errorCode").value("E007"));
    }

    @Test
    void adminRoutes_shouldAllowAdminRoleAndEnforceCsrfOnLogout() throws Exception {
        mockMvc.perform(get("/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/media").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/logout").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/logout").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login?logout=true"));
    }
}
