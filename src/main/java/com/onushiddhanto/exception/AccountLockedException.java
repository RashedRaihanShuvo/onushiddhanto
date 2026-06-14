package com.onushiddhanto.exception;

import java.time.Instant;

/**
 * Thrown when a user account is temporarily locked after repeated login failures.
 * Maps to HTTP 423 Locked.
 */
public class AccountLockedException extends RuntimeException {

    private final Instant lockedUntil;

    public AccountLockedException(Instant lockedUntil) {
        super("অ্যাকাউন্ট সাময়িকভাবে লক হয়েছে");
        this.lockedUntil = lockedUntil;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }
}
