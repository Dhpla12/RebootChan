package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

    public void check(Actor actor, String bucket, int limit, Duration window) {
        String key = bucket + ":" + actor.getId();
        Instant now = Instant.now();
        Deque<Instant> deque = hits.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (deque) {
            while (!deque.isEmpty() && deque.peekFirst().plus(window).isBefore(now)) {
                deque.removeFirst();
            }
            if (deque.size() >= limit) {
                throw new IllegalStateException("You're posting too quickly. Please wait a little and try again.");
            }
            deque.addLast(now);
        }
    }
}
