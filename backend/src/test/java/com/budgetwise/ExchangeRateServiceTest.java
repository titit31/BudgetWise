package com.budgetwise;

import com.budgetwise.finance.ExchangeRateService;
import com.budgetwise.finance.FinanceException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class ExchangeRateServiceTest {
    private HttpServer fixture(String response) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/rates", exchange -> {
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (var output = exchange.getResponseBody()) { output.write(bytes); }
        });
        server.start();
        return server;
    }
    private ExchangeRateService service(HttpServer server) {
        return new ExchangeRateService(new ObjectMapper(), "http://127.0.0.1:" + server.getAddress().getPort() + "/rates");
    }
    @Test void validProviderResponseConvertsToPhp() throws Exception {
        HttpServer server = fixture("{\"result\":\"success\",\"base_code\":\"PHP\",\"time_last_update_unix\":"
                + Instant.now().getEpochSecond() + ",\"rates\":{\"USD\":0.02}}");
        try {
            var quote = service(server).quote("USD", new BigDecimal("10.00"));
            assertEquals(new BigDecimal("500.00"), quote.phpAmount());
            assertEquals("USD", quote.currency());
        } finally { server.stop(0); }
    }
    @Test void malformedProviderResponseFailsClosed() throws Exception {
        HttpServer server = fixture("{\"result\":\"success\",\"rates\":{}}");
        try {
            var error = assertThrows(FinanceException.class,
                    () -> service(server).quote("USD", new BigDecimal("10.00")));
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatus());
        } finally { server.stop(0); }
    }
}
