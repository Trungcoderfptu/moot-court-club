package com.mootcourtclub.web.util;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding window rate limiter for client requests.
 * Uses atomic ConcurrentHashMap operations to maintain thread safety.
 */
public final class RateLimiterUtil {

    private static final int CLEANUP_THRESHOLD = 1000;
    private static final long WINDOW_MILLIS = (long) PortalConstants.COMMENT_RATE_LIMIT_WINDOW_MINUTES * 60 * 1000L;
    private static final int MAX_REQUESTS = PortalConstants.COMMENT_RATE_LIMIT_MAX;

    private static final Map<String, Deque<Long>> REQUEST_LOGS = new ConcurrentHashMap<>();

    private RateLimiterUtil() {
    }

    /**
     * Checks and acquires rate limit permission for a key using current system time.
     *
     * @param key client identifier (e.g. client IP)
     * @return true if permitted, false if rate limit exceeded
     */
    public static boolean tryAcquire(String key) {
        return tryAcquire(key, System.currentTimeMillis());
    }

    /**
     * Checks and acquires rate limit permission for a key at a specific timestamp.
     * Enables deterministic unit testing without waiting for real time elapsed.
     *
     * @param key       client identifier
     * @param nowMillis current epoch timestamp in milliseconds
     * @return true if permitted, false if rate limit exceeded
     */
    public static boolean tryAcquire(String key, long nowMillis) {
        if (key == null || key.isBlank()) {
            return false;
        }

        if (REQUEST_LOGS.size() > CLEANUP_THRESHOLD) {
            cleanUp(nowMillis);
        }

        final boolean[] permitted = new boolean[1];

        REQUEST_LOGS.compute(key.trim(), (k, deque) -> {
            if (deque == null) {
                deque = new ArrayDeque<>();
            }

            long threshold = nowMillis - WINDOW_MILLIS;
            while (!deque.isEmpty() && deque.peekFirst() <= threshold) {
                deque.pollFirst();
            }

            if (deque.size() < MAX_REQUESTS) {
                deque.addLast(nowMillis);
                permitted[0] = true;
            } else {
                permitted[0] = false;
            }

            return deque.isEmpty() ? null : deque;
        });

        return permitted[0];
    }

    /**
     * Cleans up expired entries across all keys to prevent unbounded memory growth.
     *
     * @param nowMillis current epoch timestamp in milliseconds
     */
    public static void cleanUp(long nowMillis) {
        long threshold = nowMillis - WINDOW_MILLIS;
        for (String key : REQUEST_LOGS.keySet()) {
            REQUEST_LOGS.computeIfPresent(key, (k, deque) -> {
                while (!deque.isEmpty() && deque.peekFirst() <= threshold) {
                    deque.pollFirst();
                }
                return deque.isEmpty() ? null : deque;
            });
        }
    }

    /**
     * Resets all tracked records (primarily for testing isolation).
     */
    public static void reset() {
        REQUEST_LOGS.clear();
    }
}
