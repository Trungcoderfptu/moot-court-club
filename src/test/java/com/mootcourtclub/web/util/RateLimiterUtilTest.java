package com.mootcourtclub.web.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimiterUtilTest {

    private static final long BASE_TIME = 1_700_000_000_000L;
    private static final long WINDOW_MILLIS = (long) PortalConstants.COMMENT_RATE_LIMIT_WINDOW_MINUTES * 60 * 1000L;

    @BeforeEach
    void setUp() {
        RateLimiterUtil.reset();
    }

    @Test
    void tryAcquire_shouldAllowUpToMaxRequests_withinWindow() {
        String ip = "192.168.1.10";

        assertTrue(RateLimiterUtil.tryAcquire(ip, BASE_TIME));
        assertTrue(RateLimiterUtil.tryAcquire(ip, BASE_TIME + 1_000));
        assertTrue(RateLimiterUtil.tryAcquire(ip, BASE_TIME + 2_000));
        assertFalse(RateLimiterUtil.tryAcquire(ip, BASE_TIME + 3_000));
    }

    @Test
    void tryAcquire_shouldAllowAgain_afterWindowExpires() {
        String ip = "192.168.1.20";

        assertTrue(RateLimiterUtil.tryAcquire(ip, BASE_TIME));
        assertTrue(RateLimiterUtil.tryAcquire(ip, BASE_TIME + 10_000));
        assertTrue(RateLimiterUtil.tryAcquire(ip, BASE_TIME + 20_000));
        assertFalse(RateLimiterUtil.tryAcquire(ip, BASE_TIME + 30_000));

        // After window expires for the first request
        long afterFirstExpired = BASE_TIME + WINDOW_MILLIS + 1;
        assertTrue(RateLimiterUtil.tryAcquire(ip, afterFirstExpired));
    }

    @Test
    void tryAcquire_differentKeys_shouldNotInterfere() {
        String ip1 = "10.0.0.1";
        String ip2 = "10.0.0.2";

        assertTrue(RateLimiterUtil.tryAcquire(ip1, BASE_TIME));
        assertTrue(RateLimiterUtil.tryAcquire(ip1, BASE_TIME + 1_000));
        assertTrue(RateLimiterUtil.tryAcquire(ip1, BASE_TIME + 2_000));
        assertFalse(RateLimiterUtil.tryAcquire(ip1, BASE_TIME + 3_000));

        assertTrue(RateLimiterUtil.tryAcquire(ip2, BASE_TIME + 3_000));
    }

    @Test
    void tryAcquire_shouldRejectNullOrBlankKey() {
        assertFalse(RateLimiterUtil.tryAcquire(null, BASE_TIME));
        assertFalse(RateLimiterUtil.tryAcquire("", BASE_TIME));
        assertFalse(RateLimiterUtil.tryAcquire("   ", BASE_TIME));
    }

    @Test
    void tryAcquire_shouldAutoTriggerCleanup_whenMapExceedsThreshold() {
        long oldTime = BASE_TIME - WINDOW_MILLIS - 10_000;
        for (int i = 0; i <= 1005; i++) {
            RateLimiterUtil.tryAcquire("old-ip-" + i, oldTime);
        }

        assertTrue(RateLimiterUtil.tryAcquire("active-ip", BASE_TIME));
    }
}
