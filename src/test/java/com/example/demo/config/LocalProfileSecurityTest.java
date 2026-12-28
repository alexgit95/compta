package com.example.demo.config;

import com.example.demo.service.ApiKeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Profil local : tout est accessible sans Cloudflare, et les deux ports sont étanches. */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:securitydb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "app.api.port=8081"
})
class LocalProfileSecurityTest {

    private static final RequestPostProcessor API_PORT = request -> {
        request.setLocalPort(8081);
        return request;
    };

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ApiKeyService apiKeyService;

    private MockMvc mockMvc;
    private String apiKey;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        apiKey = apiKeyService.createKey("test-" + System.nanoTime(), 1);
    }

    @Test
    void webPortIsOpenWithoutCloudflareInLocalProfile() throws Exception {
        mockMvc.perform(get("/admin/users")).andExpect(status().isOk());
    }

    @Test
    void rootRedirectsToBudget() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().is3xxRedirection());
    }

    @Test
    void loginPageNoLongerExists() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isNotFound());
    }

    @Test
    void apiKeyOnWebPortIsRefused() throws Exception {
        mockMvc.perform(get("/api/export").header("X-API-KEY", apiKey)).andExpect(status().isForbidden());
    }

    @Test
    void exportWithValidKeyOnApiPortSucceeds() throws Exception {
        mockMvc.perform(get("/api/export").header("X-API-KEY", apiKey).with(API_PORT))
                .andExpect(status().isOk());
    }

    @Test
    void exportWithoutKeyOnApiPortIsRefused() throws Exception {
        mockMvc.perform(get("/api/export").with(API_PORT)).andExpect(status().is4xxClientError());
    }

    @Test
    void exportWithInvalidKeyOnApiPortIsRefused() throws Exception {
        mockMvc.perform(get("/api/export").header("X-API-KEY", "invalide").with(API_PORT))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void webPagesAreNotServedOnApiPort() throws Exception {
        mockMvc.perform(get("/budget").header("X-API-KEY", apiKey).with(API_PORT))
                .andExpect(status().is4xxClientError());
        mockMvc.perform(post("/admin/users/create").with(API_PORT)).andExpect(status().is4xxClientError());
    }
}
