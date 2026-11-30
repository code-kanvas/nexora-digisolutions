package com.nexora.nexora.digisolutions.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class ChatRateLimiter {
    private static final int REQUEST_LIMIT = 20;
    private static final long WINDOW_NANOS = TimeUnit.MINUTES.toNanos(1);
    private static final int CLEANUP_THRESHOLD = 1000;

    private final ConcurrentHashMap<String, Window> clients = new ConcurrentHashMap<>();

    public boolean tryAcquire(String clientKey) {
        String key = clientKey == null || clientKey.isBlank() ? "unknown" : clientKey;
        long now = System.nanoTime();
        boolean[] allowed = {false};

        clients.compute(key, (ignored, current) -> {
            if (current == null || now - current.startedAtNanos() >= WINDOW_NANOS) {
                allowed[0] = true;
                return new Window(now, 1);
            }
            if (current.requestCount() >= REQUEST_LIMIT) {
                return current;
            }
            allowed[0] = true;
            return new Window(current.startedAtNanos(), current.requestCount() + 1);
        });

        if (clients.size() > CLEANUP_THRESHOLD) {
            clients.entrySet().removeIf(entry -> now - entry.getValue().startedAtNanos() >= WINDOW_NANOS);
        }
        return allowed[0];
    }

    private record Window(long startedAtNanos, int requestCount) {
    }
}
