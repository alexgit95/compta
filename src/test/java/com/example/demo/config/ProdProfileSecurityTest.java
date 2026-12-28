package com.example.demo.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Profil prod : sans JWT Cloudflare valide, rien n'est accessible. */
@SpringBootTest(properties = {
    "spring.profiles.active=prod",
    "spring.datasource.url=jdbc:h2:mem:proddb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "app.cloudflare.team-domain=monequipe.cloudflareaccess.com",
    "app.cloudflare.audience=aud-tag-123",
    "app.admin.email=admin@example.com"
})
class ProdProfileSecurityTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void requestWithoutJwtIsRefused() throws Exception {
        mockMvc.perform(get("/budget")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/admin/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/")).andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithInvalidJwtIsRefused() throws Exception {
        mockMvc.perform(get("/budget").header(CloudflareAccessFilter.JWT_HEADER, "invalide"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void staticResourcesRequireJwtToo() throws Exception {
        mockMvc.perform(get("/css/app.css")).andExpect(status().isUnauthorized());
    }
}
