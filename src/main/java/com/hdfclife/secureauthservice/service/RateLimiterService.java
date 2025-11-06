/*
 *  ***************************************************************************
 *  Copyright 2025 HDFCLIFE, Inc. All rights reserved.
 *  ***************************************************************************
 *  Shriraj (shrirajp@hdfclife.com) Sep 4, 2025
 *  ***************************************************************************
 *
 *
 */

package com.hdfclife.secureauthservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service to track and limit requests from users/IPs to prevent abuse.
 *
 * @author Shriraj
 */
@Service
@Slf4j
public class RateLimiterService {

    private final Map<String, FailedLoginAttempt> attempts = new ConcurrentHashMap<>();

    @Value("${ratelimiter.maxAttempts}")
    private int maxAttempts;

    @Value("${ratelimiter.blockTimeMs}")
    private long blockTimeMs;

    @Value("${ratelimiter.windowMs}")
    private long windowMs;

    /**
     * Checks if the given key (user/IP) is currently blocked due to excessive login attempts.
     *
     * @param key the user identifier or IP
     * @return true if blocked, false otherwise
     */
    public boolean isBlocked(String key) {
        FailedLoginAttempt attempt = attempts.get(key);
        if (attempt == null) return false;

        // If block is their
        if (attempt.blockedUntil > System.currentTimeMillis()) {
            log.warn("User/IP {} is temporarily blocked. Remaining time: {}s", key, getRemainingBlockTime(key));
            return true;
        }

        // If window expired, reset
        if (System.currentTimeMillis() - attempt.firstAttemptTime > windowMs) {
            attempts.remove(key);
            return false;
        }

        // If max attempts exceeded within window, start block
        if (attempt.count > maxAttempts) {
            attempt.blockedUntil = System.currentTimeMillis() + blockTimeMs;
            log.warn("User/IP {} exceeded max attempts. Blocking for {} ms.", key, blockTimeMs);
            return true;
        }
        return false;
    }

    /**
     * Records any login attempt (success or failure) for the given key (user/IP).
     *
     * @param key the user identifier or IP
     */
    public void recordAttempt(String key) {
        attempts.compute(key, (k, v) -> {
            long now = System.currentTimeMillis();
            if (v == null || now - v.firstAttemptTime > windowMs) {
                log.info("First attempt recorded for user/IP {}", key);
                return new FailedLoginAttempt(now);
            }
            v.increment(now);
            log.info("Attempt #{} for user/IP {}", v.count, key);
            return v;
        });
    }

    /**
     * Resets the failed login attempt counter for the given key.
     *
     * @param key the user identifier or IP
     */
    public void reset(String key) {
        attempts.remove(key);
        log.info("Failed login attempts reset for user/IP {}", key);
    }

    /**
     * Returns the remaining block time in seconds for the given key, if blocked.
     *
     * @param key the user identifier or IP
     * @return remaining block time in seconds, or 0 if not blocked
     */
    public long getRemainingBlockTime(String key) {
        FailedLoginAttempt attempt = attempts.get(key);
        if (attempt == null) return 0;
        long remaining = attempt.blockedUntil - System.currentTimeMillis();
        return remaining > 0 ? remaining / 1000 : 0;
    }

    private static class FailedLoginAttempt {
        private int count;
        private long firstAttemptTime;
        private long blockedUntil;

        FailedLoginAttempt() {
            this.firstAttemptTime = System.currentTimeMillis();
            this.count = 1;
            this.blockedUntil = 0;
        }
        FailedLoginAttempt(long now) {
            this.firstAttemptTime = now;
            this.count = 1;
            this.blockedUntil = 0;
        }
        void increment(long now) {
            count++;
        }
    }
}
