package com.example.constructionsite;

import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

final class FixedWindowLimiter {

    private record Window(long expiresAt, int count) {

    }

    private final Map<String, Window> windows = new HashMap<>();
    private final int maximumKeys;
    private final Clock clock;

    FixedWindowLimiter(int maximumKeys, Clock clock) {
        this.maximumKeys = maximumKeys;
        this.clock = clock;
    }

    synchronized boolean allow(
            String key,
            int maximum,
            Duration duration
    ) {
        long now = clock.millis();
        Window window = windows.get(key);

        if (window != null && window.expiresAt() > now) {
            if (window.count() >= maximum) {
                return false;
            }

            windows.put(
                    key,
                    new Window(window.expiresAt(), window.count() + 1)
            );
            return true;
        }

        windows.entrySet().removeIf(
                entry -> entry.getValue().expiresAt() <= now
        );

        // Do not evict active counters to accommodate new attacker keys.
        if (windows.size() >= maximumKeys) {
            return false;
        }

        windows.put(
                key,
                new Window(now + duration.toMillis(), 1)
        );
        return true;
    }
}
