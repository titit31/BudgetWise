package com.budgetwise;

import com.budgetwise.dto.LoginRequest;
import com.budgetwise.dto.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Module 1 & 2: Complete User Registration, Login, Session, and Role-Based Authorization Flow")
    void testFullAuthenticationFlow() throws Exception {
        // 1. Register a student user
        RegisterRequest registerReq = new RegisterRequest(
                "Test Student",
                "student1@budgetwise.local",
                "StudentPass123!",
                "StudentPass123!"
        );

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("student1@budgetwise.local"))
                .andExpect(jsonPath("$.data.role").value("ROLE_STUDENT"));

        // 2. Prevent duplicate email registration
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));

        // 3. Login with registered student
        LoginRequest loginReq = new LoginRequest("student1@budgetwise.local", "StudentPass123!");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("ROLE_STUDENT"))
                .andReturn();

        MockHttpSession studentSession = (MockHttpSession) loginResult.getRequest().getSession(false);

        // 4. Access authenticated student profile with session
        mockMvc.perform(get("/api/user/profile").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("student1@budgetwise.local"));

        // 5. Student attempting to access admin endpoint must return 403 Forbidden
        mockMvc.perform(get("/api/admin/users").session(studentSession))
                .andExpect(status().isForbidden());

        // 6. Login as the provisioned Admin account
        LoginRequest adminLogin = new LoginRequest("admin@test.local", "AdminTestPassword123!");
        MvcResult adminLoginResult = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("ROLE_ADMIN"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) adminLoginResult.getRequest().getSession(false);

        // 7. Admin successfully accesses /api/admin/users
        mockMvc.perform(get("/api/admin/users").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());

        // 8. Admin accesses /api/admin/stats
        mockMvc.perform(get("/api/admin/stats").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalUsers").isNumber());

        // 9. Session invalidation on logout
        mockMvc.perform(post("/api/auth/logout").with(csrf()).session(studentSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
