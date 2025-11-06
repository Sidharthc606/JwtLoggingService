package com.hdfclife.secureauthservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class RateLimiterServiceTest {
    private RateLimiterService rateLimiterService;
    private final String testKey = "user1";
    private final int maxAttempts = 3;
    private final long blockTimeMs = 2000;
    private final long windowMs = 3000;

    @BeforeEach
    void setUp() {
        rateLimiterService = new RateLimiterService();
        ReflectionTestUtils.setField(rateLimiterService, "maxAttempts", maxAttempts);
        ReflectionTestUtils.setField(rateLimiterService, "blockTimeMs", blockTimeMs);
        ReflectionTestUtils.setField(rateLimiterService, "windowMs", windowMs);
    }

    @Test
    void testAllowRequestsWithinLimit() {
        for (int i = 0; i < maxAttempts; i++) {
            rateLimiterService.recordAttempt(testKey);
            assertFalse(rateLimiterService.isBlocked(testKey));
        }
    }

    @Test
    void testBlockAfterExceedingLimit() {
        for (int i = 0; i <= maxAttempts; i++) {
            rateLimiterService.recordAttempt(testKey);
        }
        assertTrue(rateLimiterService.isBlocked(testKey));
    }

    @Test
    void testResetMethodWorks() {
        for (int i = 0; i <= maxAttempts; i++) {
            rateLimiterService.recordAttempt(testKey);
        }
        assertTrue(rateLimiterService.isBlocked(testKey));
        rateLimiterService.reset(testKey);
        assertFalse(rateLimiterService.isBlocked(testKey));
    }

    @Test
    void testGetRemainingBlockTime() {
        for (int i = 0; i <= maxAttempts; i++) {
            rateLimiterService.recordAttempt(testKey);
        }
        // Trigger block
        rateLimiterService.isBlocked(testKey);
        long remaining = rateLimiterService.getRemainingBlockTime(testKey);
        assertTrue(remaining > 0);
        rateLimiterService.reset(testKey);
        assertEquals(0, rateLimiterService.getRemainingBlockTime(testKey));
    }

    @Test
    void testMultipleUsersTrackedIndependently() {
        String key2 = "user2";
        for (int i = 0; i <= maxAttempts; i++) {
            rateLimiterService.recordAttempt(testKey);
        }
        for (int i = 0; i < maxAttempts; i++) {
            rateLimiterService.recordAttempt(key2);
        }
        assertTrue(rateLimiterService.isBlocked(testKey));
        assertFalse(rateLimiterService.isBlocked(key2));
    }





    @Test
    void testRapidRequestsAtBoundary() {
        for (int i = 0; i < maxAttempts; i++) {
            rateLimiterService.recordAttempt(testKey);
        }
        assertFalse(rateLimiterService.isBlocked(testKey));
        rateLimiterService.recordAttempt(testKey);
        assertTrue(rateLimiterService.isBlocked(testKey));
    }

    @Test
    void testConcurrentAccess() throws InterruptedException {
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        for (int t = 0; t < threadCount; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i <= maxAttempts; i++) {
                    rateLimiterService.recordAttempt(testKey);
                }
            });
        }
        for (Thread thread : threads) thread.start();
        for (Thread thread : threads) thread.join();
        assertTrue(rateLimiterService.isBlocked(testKey));
    }

    @Test
    void testResetNonExistentKey() {
        rateLimiterService.reset("nonexistent");
        assertFalse(rateLimiterService.isBlocked("nonexistent"));
    }

    @Test
    void testGetRemainingBlockTimeNonExistentKey() {
        assertEquals(0, rateLimiterService.getRemainingBlockTime("nonexistent"));
    }
}
