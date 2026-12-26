package com.example.rentvideo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.example.rentvideo.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RentVideoApiIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Test
    void registrationDefaultsToCustomerHashesPasswordAndSupportsBasicLogin() throws Exception {
        String email = "customer-" + UUID.randomUUID() + "@example.com";
        String password = "safe-password-123";
        String registration = """
                {
                  "email": "%s",
                  "password": "%s",
                  "firstName": "Rita",
                  "lastName": "Renter"
                }
                """.formatted(email, password);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        var savedUser = users.findByEmailIgnoreCase(email).orElseThrow();
        org.junit.jupiter.api.Assertions.assertNotEquals(password, savedUser.getPasswordHash());
        org.junit.jupiter.api.Assertions.assertTrue(savedUser.getPasswordHash().startsWith("$2"));

        mockMvc.perform(post("/api/auth/login").with(httpBasic(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void customersCanBrowseAvailableVideosButCannotManageVideosOrRegisterAsAdmin() throws Exception {
        String email = "browse-" + UUID.randomUUID() + "@example.com";
        String password = "safe-password-456";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s","firstName":"Sam","lastName":"Viewer"}
                                """.formatted(email, password)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/videos/available"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/videos/available").with(httpBasic(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/videos").with(httpBasic(email, password)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/videos")
                        .with(httpBasic(email, password))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Example","director":"Director","genre":"Drama","available":true}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin-%s@example.com","password":"safe-password-789","firstName":"A","lastName":"B","role":"ADMIN"}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateUpdateBrowseAndDeleteVideos() throws Exception {
        String video = """
                {"title":"The Example","director":"A Director","genre":"Drama","available":true}
                """;
        var created = mockMvc.perform(post("/api/videos")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(video))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.available").value(true))
                .andReturn();

        String location = created.getResponse().getHeader("Location");
        mockMvc.perform(get("/api/videos/available").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title == 'The Example')]").exists());
        mockMvc.perform(put(location)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"The Example","director":"A Director","genre":"Drama","available":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
        mockMvc.perform(delete(location).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminCanRegisterAnotherAdminThroughRegistrationEndpoint() throws Exception {
        String email = "admin-" + UUID.randomUUID() + "@example.com";
        mockMvc.perform(post("/api/auth/register")
                        .with(user("existing-admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "safe-password-456",
                                  "firstName": "New",
                                  "lastName": "Admin",
                                  "role": "ADMIN"
                                }
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
