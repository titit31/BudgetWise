package com.budgetwise;

import com.budgetwise.entity.AuthProvider;
import com.budgetwise.entity.Role;
import com.budgetwise.entity.User;
import com.budgetwise.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FinanceHardeningIntegrationTest {
    private static final AtomicInteger UPSTREAM_CALLS = new AtomicInteger();
    // This loopback HTTP server is a deterministic upstream outage, not a live provider.
    private static final HttpServer UNAVAILABLE_PROVIDER = startUnavailableProvider();
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    private String owner, other;
    private final LocalDate date = LocalDate.now(ZoneId.of("Asia/Manila"));

    private static HttpServer startUnavailableProvider() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/rates", exchange -> {
                UPSTREAM_CALLS.incrementAndGet();
                exchange.sendResponseHeaders(503, -1);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) { throw new IllegalStateException("Cannot start local test provider", e); }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:budgetwisehardening;DB_CLOSE_DELAY=-1;MODE=MySQL");
        registry.add("app.exchange.endpoint", () -> "http://127.0.0.1:" + UNAVAILABLE_PROVIDER.getAddress().getPort() + "/rates");
    }

    @AfterAll static void closeProvider() { UNAVAILABLE_PROVIDER.stop(0); }

    @BeforeEach void createUsers() {
        owner = "owner-" + UUID.randomUUID() + "@example.local";
        other = "other-" + UUID.randomUUID() + "@example.local";
        users.saveAndFlush(new User("Finance Test Owner", owner, null, Role.ROLE_STUDENT, AuthProvider.LOCAL));
        users.saveAndFlush(new User("Finance Test Other", other, null, Role.ROLE_STUDENT, AuthProvider.LOCAL));
    }

    private MockHttpServletRequestBuilder actor(MockHttpServletRequestBuilder request, String email) {
        return request.with(user(email).roles("STUDENT")).with(csrf());
    }
    private String body(Map<String, ?> value) throws Exception { return json.writeValueAsString(value); }
    private long id(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString()).path("data").path("id").asLong();
    }
    private long category(String email) throws Exception {
        var response = mvc.perform(actor(get("/api/finance/categories"), email))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isArray()).andReturn();
        return json.readTree(response.getResponse().getContentAsString()).path("data").get(0).path("id").asLong();
    }
    private Map<String, Object> transaction(long category, String amount, String requestId) {
        return Map.of("type", "EXPENSE", "amount", amount, "categoryId", category,
                "transactionDate", date.toString(), "description", "Test expense", "requestId", requestId);
    }
    private ResultActions save(String email, Map<String, ?> payload) throws Exception {
        return mvc.perform(actor(post("/api/finance/transactions"), email)
                .contentType(MediaType.APPLICATION_JSON).content(body(payload)));
    }
    private void records(String email, int count) throws Exception {
        mvc.perform(actor(get("/api/finance/transactions"), email))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(count));
    }

    @Test void validExpenseStoredAndBalanceUpdated() throws Exception {
        save(owner, transaction(category(owner), "120.50", UUID.randomUUID().toString()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.amount").value(120.50));
        records(owner, 1);
        mvc.perform(actor(get("/api/finance/balance"), owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.expenses").value(120.50))
                .andExpect(jsonPath("$.data.balance").value(-120.50));
    }

    @Test void invalidNegativeAmountRejectedWith400() throws Exception {
        save(owner, transaction(category(owner), "-1", UUID.randomUUID().toString()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.amount").exists());
        records(owner, 0);
    }

    @Test void unauthenticatedRequestReturns401Json() throws Exception {
        mvc.perform(get("/api/finance/transactions")).andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test void adminCannotAccessStudentFinanceReturns403() throws Exception {
        mvc.perform(get("/api/finance/categories").with(user("admin@example.local").roles("ADMIN")))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.success").value(false));
    }

    @Test void crossOwnerUpdateAndDeleteReturn404() throws Exception {
        long ownCategory = category(owner);
        long otherCategory = category(other);
        String key = UUID.randomUUID().toString();
        long tx = id(save(owner, transaction(ownCategory, "50", key)).andExpect(status().isCreated()));
        mvc.perform(actor(put("/api/finance/transactions/" + tx), other)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(transaction(otherCategory, "900", UUID.randomUUID().toString()))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.success").value(false));
        mvc.perform(actor(delete("/api/finance/transactions/" + tx), other))
                .andExpect(status().isNotFound());
        records(owner, 1);
        records(other, 0);
        mvc.perform(actor(delete("/api/finance/transactions/" + tx), owner)).andExpect(status().isOk());
        records(owner, 0);
    }

    @Test void crossOwnerCategoryCannotBeUsed() throws Exception {
        save(other, transaction(category(owner), "30", UUID.randomUUID().toString()))
                .andExpect(status().isNotFound());
        records(other, 0);
    }

    @Test void identicalRetryDoesNotDuplicateAndChangedPayloadConflicts() throws Exception {
        long cat = category(owner);
        String key = UUID.randomUUID().toString();
        var payload = transaction(cat, "50.00", key);
        long first = id(save(owner, payload).andExpect(status().isCreated()));
        long retry = id(save(owner, payload).andExpect(status().isCreated()));
        assertEquals(first, retry);
        save(owner, transaction(cat, "80", key)).andExpect(status().isConflict());
        records(owner, 1);
    }

    @Test void duplicateCategoryReturns409() throws Exception {
        category(owner);
        mvc.perform(actor(post("/api/finance/categories"), owner)
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("name", "Food"))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.success").value(false));
    }

    @Test void budgetWarningsAndDuplicatePeriodAreEnforced() throws Exception {
        long cat = category(owner);
        var payload = Map.of("period", "MONTHLY", "startDate", date.toString(), "limitAmount", "100");
        mvc.perform(actor(post("/api/finance/budgets"), owner).contentType(MediaType.APPLICATION_JSON)
                .content(body(payload))).andExpect(status().isCreated());
        mvc.perform(actor(post("/api/finance/budgets"), owner).contentType(MediaType.APPLICATION_JSON)
                .content(body(payload))).andExpect(status().isConflict());
        save(owner, transaction(cat, "80", UUID.randomUUID().toString())).andExpect(status().isCreated());
        mvc.perform(actor(get("/api/finance/budgets"), owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].alertLevel").value(1));
        save(owner, transaction(cat, "21", UUID.randomUUID().toString())).andExpect(status().isCreated());
        mvc.perform(actor(get("/api/finance/budgets"), owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].alertLevel").value(2));
    }

    @Test void invalidPaginationReturns400() throws Exception {
        mvc.perform(actor(get("/api/finance/transactions").param("size", "101"), owner))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false));
    }

    @Test void simulatedExternalFailureReturns503AndDoesNotSaveExpense() throws Exception {
        long cat = category(owner);
        int calls = UPSTREAM_CALLS.get();
        mvc.perform(actor(post("/api/finance/exchange/expenses"), owner)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("currency", "USD", "amount", "10.00", "categoryId", cat,
                        "transactionDate", date.toString(), "description", "Failure test",
                        "requestId", UUID.randomUUID().toString()))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false));
        assertTrue(UPSTREAM_CALLS.get() > calls, "The backend must actually call the simulated upstream HTTP service");
        records(owner, 0);
    }

    @Test void missingFinanceRouteReturns404Json() throws Exception {
        mvc.perform(actor(get("/api/finance/does-not-exist"), owner))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.success").value(false));
    }

    @Test void untrustedCorsOriginRejected() throws Exception {
        mvc.perform(options("/api/finance/transactions")
                .header("Origin", "https://untrusted.example")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    @Test void validCorsOriginAllowed() throws Exception {
        mvc.perform(options("/api/finance/transactions")
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
