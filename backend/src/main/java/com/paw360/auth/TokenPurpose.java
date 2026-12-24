package com.paw360.auth;

import java.time.Duration;

/** Why a secret link was sent, and how long it works. */
public enum TokenPurpose {
    RESET_PASSWORD(Duration.ofMinutes(30)),
    VERIFY_EMAIL(Duration.ofDays(2));

    private final Duration validFor;

    TokenPurpose(Duration validFor) {
        this.validFor = validFor;
    }

    Duration validFor() { return validFor; }
}
