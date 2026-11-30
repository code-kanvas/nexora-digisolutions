package com.nexora.nexora.digisolutions.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatRateLimiterTest {
    @Test
    void limitsEachClientToTwentyRequestsPerMinute() {
        ChatRateLimiter rateLimiter = new ChatRateLimiter();

        for (int request = 0; request < 20; request++) {
            assertTrue(rateLimiter.tryAcquire("198.51.100.10"));
        }
        assertFalse(rateLimiter.tryAcquire("198.51.100.10"));
        assertTrue(rateLimiter.tryAcquire("198.51.100.11"));
    }
}
