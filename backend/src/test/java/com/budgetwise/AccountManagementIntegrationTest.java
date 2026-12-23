package com.budgetwise;

import com.budgetwise.entity.User;
import com.budgetwise.repository.UserRepository;
import com.budgetwise.service.PasswordRecoveryMail;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountManagementIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @MockBean PasswordRecoveryMail mail;
    private final String email = "test-" + UUID.randomUUID() + "@example.local";
    private final String old = "LocalTestPassword123!";
    private final String changed = "ChangedTestPassword123!";
    private final String reset = "ResetTestPassword123!";
    private String body(Map<String, String> fields) throws Exception { return json.writeValueAsString(fields); }
    private void register() throws Exception {
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", email, "fullName", "Test Student", "password", old, "confirmPassword", old))))
                .andExpect(status().isCreated());
    }
    private MockHttpSession login(String password) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", email, "password", password))))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }
    private void rejectLogin(String password) throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", email, "password", password))))
                .andExpect(status().isUnauthorized());
    }
    private String requestReset() throws Exception {
        mvc.perform(post("/api/auth/forgot-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", email))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").doesNotExist());
        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(mail).send(eq(email), token.capture());
        return token.getValue();
    }
    @Test void profileChangeAndPasswordRecovery() throws Exception {
        register();
        MockHttpSession session = login(old);
        MockHttpSession secondSession = login(old);
        mvc.perform(get("/api/user/profile").session(session)).andExpect(status().isOk());
        mvc.perform(put("/api/user/profile").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("fullName", "Unauthorized")))).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/user/profile").session(session).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("fullName", "No CSRF")))).andExpect(status().isForbidden());
        mvc.perform(put("/api/user/profile").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("fullName", "Updated Student", "role", "ROLE_ADMIN", "email", "other@example.local"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.fullName").value("Updated Student"))
                .andExpect(jsonPath("$.data.role").value("ROLE_STUDENT")).andExpect(jsonPath("$.data.email").value(email));
        assertEquals("Updated Student", users.findByEmailIgnoreCase(email).orElseThrow().getFullName());
        mvc.perform(get("/api/admin/users").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/api/user/change-password").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("currentPassword", "wrongPassword", "newPassword", changed, "confirmPassword", changed))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/user/change-password").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("currentPassword", old, "newPassword", changed, "confirmPassword", reset))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/user/change-password").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("currentPassword", old, "newPassword", changed, "confirmPassword", changed))))
                .andExpect(status().isOk());
        mvc.perform(get("/api/user/profile").session(secondSession)).andExpect(status().isUnauthorized());
        rejectLogin(old);
        MockHttpSession afterChange = login(changed);
        String token = requestReset();
        User stored = users.findByEmailIgnoreCase(email).orElseThrow();
        assertNotEquals(token, stored.getResetTokenHash());
        assertEquals(64, stored.getResetTokenHash().length());
        assertTrue(encoder.matches(changed, stored.getPassword()));
        String resetBody = body(Map.of("token", token, "newPassword", reset, "confirmPassword", reset));
        mvc.perform(post("/api/auth/reset-password").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(resetBody))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/reset-password").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(resetBody))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/user/profile").session(afterChange)).andExpect(status().isUnauthorized());
        rejectLogin(changed); login(reset);
        assertNull(users.findByEmailIgnoreCase(email).orElseThrow().getResetTokenHash());
    }
    @Test void expiredTokenRejected() throws Exception {
        register();
        String token = requestReset();
        User user = users.findByEmailIgnoreCase(email).orElseThrow();
        user.setResetTokenExpiresAt(LocalDateTime.now(ZoneOffset.UTC).minusMinutes(1));
        users.saveAndFlush(user);
        mvc.perform(post("/api/auth/reset-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("token", token, "newPassword", reset, "confirmPassword", reset))))
                .andExpect(status().isBadRequest());
        login(old);
    }
    @Test void smtpFailureReturnsSafeRecoveryMessage() throws Exception {
        register();
        org.mockito.Mockito.doThrow(new org.springframework.mail.MailSendException("simulated SMTP outage"))
                .when(mail).send(eq(email), org.mockito.ArgumentMatchers.anyString());
        mvc.perform(post("/api/auth/forgot-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("email", email))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("retry later")))
                .andExpect(jsonPath("$.data").doesNotExist());
        login(old);
    }
}
