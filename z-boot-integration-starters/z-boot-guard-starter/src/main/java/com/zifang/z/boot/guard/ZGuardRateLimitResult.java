package com.zifang.z.boot.guard;

/**
 * 限流决策结果。
 */
public final class ZGuardRateLimitResult {

    private final boolean allowed;
    private final long remaining;
    private final long limit;
    private final long retryAfterSeconds;

    private ZGuardRateLimitResult(boolean allowed, long remaining, long limit, long retryAfterSeconds) {
        this.allowed = allowed;
        this.remaining = remaining;
        this.limit = limit;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public static ZGuardRateLimitResult allow(long remaining, long limit) {
        return new ZGuardRateLimitResult(true, remaining, limit, 0);
    }

    public static ZGuardRateLimitResult deny(long limit, long retryAfterSeconds) {
        return new ZGuardRateLimitResult(false, 0, limit, retryAfterSeconds);
    }

    public boolean isAllowed() {
        return allowed;
    }

    public long getRemaining() {
        return remaining;
    }

    public long getLimit() {
        return limit;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
