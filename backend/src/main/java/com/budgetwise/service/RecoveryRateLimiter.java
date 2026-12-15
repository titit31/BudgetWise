package com.budgetwise.service;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class RecoveryRateLimiter {
    private record Window(long expires, int count) {}
    private final Map<String, Window> requests = new HashMap<>();

    public synchronized boolean allow(String key) {
        long now = Instant.now().getEpochSecond();
        requests.entrySet().removeIf(e -> e.getValue().expires() <= now);
        Window current = requests.get(key);
        if (current == null) {
            if (requests.size() >= 10000) return false;
            requests.put(key, new Window(now + 900, 1));
            return true;
        }
        if (current.count() >= 15) return false;
        requests.put(key, new Window(current.expires(), current.count() + 1));
        return true;
    }
}
