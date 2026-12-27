package com.msdairy.security;

import com.msdairy.exception.ApiException;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory rate limiter for login attempts.
 * Blocks a key (ip + identifier) after too many failed attempts for a short period.
 */
@Component
public class LoginRateLimiter {
    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 15 * 60 * 1000L; // 15 minutes
    private static final long LOCK_MS = 15 * 60 * 1000L;

    private static class Attempt {
        int count;
        long firstAttemptAt = System.currentTimeMillis();
        long lockedUntil = 0;
    }

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public void check(String key) {
        Attempt a = attempts.get(key);
        if (a == null) return;
        long now = System.currentTimeMillis();
        if (a.lockedUntil > now) {
            long mins = Math.max(1, (a.lockedUntil - now + 59999) / 60000);
            throw new ApiException("Too many failed attempts. Try again in " + mins + " minute(s).", 429);
        }
        if (now - a.firstAttemptAt > WINDOW_MS) {
            attempts.remove(key);
        }
    }

    public void onFailure(String key) {
        Attempt a = attempts.computeIfAbsent(key, k -> new Attempt());
        long now = System.currentTimeMillis();
        if (now - a.firstAttemptAt > WINDOW_MS) {
            a.count = 0;
            a.firstAttemptAt = now;
        }
        a.count++;
        if (a.count >= MAX_ATTEMPTS) {
            a.lockedUntil = now + LOCK_MS;
        }
    }

    public void onSuccess(String key) {
        attempts.remove(key);
    }
}
