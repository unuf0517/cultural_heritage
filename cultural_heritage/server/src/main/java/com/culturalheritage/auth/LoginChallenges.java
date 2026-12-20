package com.culturalheritage.auth;

import com.culturalheritage.exception.AuthException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** 单实例登录验证码与固定窗口限流。验证成功时原子消费验证码。 */
@Component
public class LoginChallenges {
    private static final int MAX_ENTRIES = 20_000;
    private final Map<String, Challenge> challenges = new HashMap<>();
    private final Map<String, Window> attempts = new HashMap<>();

    public synchronized void limit(String key, int maximum, long seconds) {
        Instant now = Instant.now();
        attempts.entrySet().removeIf(item -> !item.getValue().until().isAfter(now));
        Window window = attempts.get(key);
        if (window == null) {
            checkCapacity(attempts);
            attempts.put(key, new Window(1, now.plusSeconds(seconds)));
        } else if (window.count() >= maximum) {
            throw new AuthException(HttpStatus.TOO_MANY_REQUESTS, "操作过于频繁，请稍后再试");
        } else {
            attempts.put(key, new Window(window.count() + 1, window.until()));
        }
    }

    public synchronized void put(String key, String code, long seconds, int retries) {
        Instant now = Instant.now();
        challenges.entrySet().removeIf(item -> !item.getValue().expires().isAfter(now));
        if (!challenges.containsKey(key)) {
            checkCapacity(challenges);
        }
        challenges.put(key, new Challenge(code, now.plusSeconds(seconds), retries));
    }

    public synchronized void discard(String key, String code) {
        Challenge current = challenges.get(key);
        if (current != null && current.code().equals(code)) {
            challenges.remove(key);
        }
    }

    public synchronized boolean consume(String key, String response) {
        Challenge current = challenges.remove(key);
        if (current == null || !current.expires().isAfter(Instant.now())) {
            return false;
        }
        if (MessageDigest.isEqual(current.code().getBytes(StandardCharsets.UTF_8),
                response.getBytes(StandardCharsets.UTF_8))) {
            return true;
        }
        if (current.remaining() > 1) {
            challenges.put(key, new Challenge(current.code(), current.expires(), current.remaining() - 1));
        }
        return false;
    }

    private static void checkCapacity(Map<?, ?> store) {
        if (store.size() >= MAX_ENTRIES) {
            throw new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "请求过多，请稍后再试");
        }
    }

    private record Challenge(String code, Instant expires, int remaining) {}
    private record Window(int count, Instant until) {}
}
