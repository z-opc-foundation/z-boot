package com.zifang.z.boot.guard;

import com.zifang.z.cache.client.ZCacheClient;
import com.zifang.z.cache.client.lock.DistributedLock;
import com.zifang.z.cache.client.lock.Lock;
import com.zifang.z.cache.client.lock.LockReleaseException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.DisposableBean;

import java.util.function.Supplier;

/**
 * 基于 z-cache 的分布式锁门面。
 */
public class ZGuardLockService implements DisposableBean {

    private static final Logger log = LogManager.getLogger(ZGuardLockService.class);

    private final DistributedLock locks;
    private final String keyPrefix;

    public ZGuardLockService(ZCacheClient client, ZGuardProperties properties) {
        this.locks = client.distributedLock();
        this.keyPrefix = normalizePrefix(properties.getKeyPrefix());
    }

    public Lock tryLock(String key, long ttlMs) {
        return locks.tryLock(fullKey(key), ttlMs);
    }

    public Lock tryLock(String key, long ttlMs, long waitMs) {
        return locks.tryLock(fullKey(key), ttlMs, waitMs);
    }

    public void unlock(Lock lock) throws LockReleaseException {
        locks.unlock(lock);
    }

    public boolean renew(Lock lock, long ttlMs) {
        return locks.renew(lock, ttlMs);
    }

    public <T> T executeWithLock(String key, long ttlMs, Supplier<T> action) {
        return executeWithLock(key, ttlMs, 0, action);
    }

    public <T> T executeWithLock(String key, long ttlMs, long waitMs, Supplier<T> action) {
        Lock lock = tryLock(key, ttlMs, waitMs);
        if (lock == null) {
            throw new ZGuardException("获取分布式锁超时: key=" + fullKey(key) + ", waitMs=" + waitMs);
        }
        try {
            return action.get();
        } finally {
            try {
                unlock(lock);
            } catch (Exception e) {
                log.warn("释放分布式锁失败: key={}", lock.getKey(), e);
            }
        }
    }

    private String fullKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("lock key must not be blank");
        }
        return keyPrefix + key;
    }

    static String normalizePrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return "z:guard:";
        }
        return prefix;
    }

    @Override
    public void destroy() {
        locks.close();
    }
}
