package com.paw360.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Counts wrong passwords, so nobody can keep guessing. After 10 mistakes for one email,
 * login is blocked until 15 minutes after the first mistake. Resetting the password unblocks it.
 */
@Component
public class LoginAttempts {

    static final int MAX_MISTAKES = 10;
    static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int CLEAN_UP_AT = 10_000;

    private record Mistakes(int count, Instant since) {

        boolean isOver(Instant now) {
            return since.plus(WINDOW).isBefore(now);
        }
    }

    private final Map<String, Mistakes> byEmail = new ConcurrentHashMap<>();

    public boolean isBlocked(String email) {
        Mistakes mistakes = byEmail.get(AuthService.cleanEmail(email));
        return mistakes != null && mistakes.count() >= MAX_MISTAKES && !mistakes.isOver(Instant.now());
    }

    public void addMistake(String email) {
        Instant now = Instant.now();
        if (byEmail.size() >= CLEAN_UP_AT) byEmail.values().removeIf(mistakes -> mistakes.isOver(now));
        byEmail.compute(AuthService.cleanEmail(email), (key, old) ->
                old == null || old.isOver(now) ? new Mistakes(1, now) : new Mistakes(old.count() + 1, old.since()));
    }

    public void clear(String email) {
        byEmail.remove(AuthService.cleanEmail(email));
    }
}
