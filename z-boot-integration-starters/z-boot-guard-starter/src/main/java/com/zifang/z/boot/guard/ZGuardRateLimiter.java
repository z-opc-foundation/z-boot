package com.zifang.z.boot.guard;

import com.zifang.z.cache.client.ZCacheClient;

/**
 * 基于 z-cache INCR 的分布式固定窗口限流器。
 */
public class ZGuardRateLimiter {

    private final ZCacheClient client;
    private final String keyPrefix;

    public ZGuardRateLimiter(ZCacheClient client, ZGuardProperties properties) {
        this.client = client;
        this.keyPrefix = ZGuardLockService.normalizePrefix(properties.getKeyPrefix());
    }

    public ZGuardRateLimitResult tryAcquire(String key, int limit, long windowSeconds) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("rate limit key must not be blank");
        }
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be > 0");
        }
        if (windowSeconds <= 0) {
            throw new IllegalArgumentException("windowSeconds must be > 0");
        }

        long windowMillis = windowSeconds * 1000L;
        long now = System.currentTimeMillis();
        long windowIndex = now / windowMillis;
        String bucketKey = keyPrefix + "rl:" + key + ":" + windowIndex;

        Long count = client.incr(bucketKey);
        if (count == null) {
            throw new ZGuardException("限流计数失败: key=" + key);
        }
        if (count == 1) {
            client.pexpire(bucketKey, windowMillis + 1000L);
        }
        if (count > limit) {
            long retryMillis = windowMillis - (now % windowMillis);
            long retryAfterSeconds = Math.max(1L, (retryMillis + 999L) / 1000L);
            return ZGuardRateLimitResult.deny(limit, retryAfterSeconds);
        }
        return ZGuardRateLimitResult.allow(limit - count, limit);
    }
}
