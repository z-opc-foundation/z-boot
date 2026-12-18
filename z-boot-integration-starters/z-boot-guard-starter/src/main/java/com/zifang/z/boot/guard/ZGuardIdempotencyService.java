package com.zifang.z.boot.guard;

import com.zifang.z.cache.client.ZCacheClient;
import com.zifang.z.cache.common.protocol.RespBulkString;
import com.zifang.z.cache.common.protocol.RespInteger;
import com.zifang.z.cache.common.protocol.RespSimpleString;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.UUID;

/**
 * 基于 z-cache SET NX EX 的幂等服务。
 */
public class ZGuardIdempotencyService {

    private static final Logger log = LogManager.getLogger(ZGuardIdempotencyService.class);

    private static final String COMPARE_AND_DELETE_SCRIPT =
            "if redis.call('GET', KEYS[1]) == ARGV[1] then "
                    + "return redis.call('DEL', KEYS[1]) else return 0 end";

    private final ZCacheClient client;
    private final String keyPrefix;

    public ZGuardIdempotencyService(ZCacheClient client, ZGuardProperties properties) {
        this.client = client;
        this.keyPrefix = ZGuardLockService.normalizePrefix(properties.getKeyPrefix());
    }

    public Lease tryAcquire(String key, long ttlSeconds) {
        return tryAcquire(key, ttlSeconds, UUID.randomUUID().toString());
    }

    public Lease tryAcquire(String key, long ttlSeconds, String token) {
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("ttlSeconds must be > 0");
        }
        String fullKey = fullKey(key);
        Object resp = client.sendCommand("SET", fullKey, token, "NX", "EX", String.valueOf(ttlSeconds));
        if (isOk(resp)) {
            return new Lease(fullKey, token);
        }
        return null;
    }

    public boolean executeOnce(String key, long ttlSeconds, Runnable action) {
        Lease lease = tryAcquire(key, ttlSeconds);
        if (lease == null) {
            return false;
        }
        try {
            action.run();
            return true;
        } catch (RuntimeException | Error e) {
            lease.release();
            throw e;
        }
    }

    private boolean release(String key, String token) {
        try {
            Object resp = client.sendCommand("EVAL", COMPARE_AND_DELETE_SCRIPT, "1", key, token);
            if (resp instanceof RespInteger) {
                return ((RespInteger) resp).getValue() > 0;
            }
            if (resp instanceof Number) {
                return ((Number) resp).longValue() > 0;
            }
            log.warn("幂等 key 原子释放返回非预期响应类型: {}, 回退到 GET+DEL: key={}",
                    resp == null ? "null" : resp.getClass().getName(), key);
            String current = client.get(key);
            if (token.equals(current)) {
                Long deleted = client.del(key);
                return deleted != null && deleted > 0;
            }
            return false;
        } catch (Exception e) {
            log.warn("幂等 key 原子释放失败，回退到 GET+DEL: key={}", key, e);
            String current = client.get(key);
            if (token.equals(current)) {
                Long deleted = client.del(key);
                return deleted != null && deleted > 0;
            }
            return false;
        }
    }

    private String fullKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("idempotency key must not be blank");
        }
        return keyPrefix + "idem:" + key;
    }

    private static boolean isOk(Object resp) {
        if (resp instanceof RespSimpleString) {
            return "OK".equals(((RespSimpleString) resp).getValue());
        }
        if (resp instanceof RespBulkString) {
            return "OK".equals(((RespBulkString) resp).getString());
        }
        return "OK".equals(String.valueOf(resp));
    }

    public final class Lease {
        private final String key;
        private final String token;

        private Lease(String key, String token) {
            this.key = key;
            this.token = token;
        }

        public String getKey() {
            return key;
        }

        public String getToken() {
            return token;
        }

        public boolean release() {
            return ZGuardIdempotencyService.this.release(key, token);
        }
    }
}
