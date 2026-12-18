package com.zifang.z.boot.guard;

import com.zifang.z.cache.client.ZCacheClient;
import com.zifang.z.cache.client.lock.Lock;
import com.zifang.z.cache.core.server.RedisServer;
import com.zifang.z.cache.spring.ZCacheAutoConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ZGuardServicesTest {

    private RedisServer server;
    private ZCacheClient client;
    private ZGuardProperties properties;

    @BeforeEach
    void setUp() throws Exception {
        int port = freePort();
        server = new RedisServer("127.0.0.1", port, 1024);
        Thread t = new Thread(() -> {
            try {
                server.start();
            } catch (Throwable ignore) {
                // shutdown
            }
        });
        t.setDaemon(true);
        t.start();
        waitUntilRunning();

        client = new ZCacheClient("127.0.0.1", port);
        client.connect();
        properties = new ZGuardProperties();
        properties.setKeyPrefix("z:test:guard:");
    }

    @AfterEach
    void tearDown() {
        if (client != null) {
            client.close();
        }
        if (server != null && server.isRunning()) {
            server.stop();
        }
    }

    @Test
    void lockRejectsSecondHolderAndReleases() throws Exception {
        ZGuardLockService locks = new ZGuardLockService(client, properties);
        String result = locks.executeWithLock("order:1", 5000, () -> {
            Lock second = locks.tryLock("order:1", 5000);
            assertNull(second, "同一 key 在持有期间第二次加锁必须失败");
            return "done";
        });
        assertEquals("done", result);
        Lock after = locks.tryLock("order:1", 5000);
        assertNotNull(after, "释放后可再次加锁");
        locks.unlock(after);
        locks.destroy();
    }

    @Test
    void idempotencyAcquiresOnceAndReleasesOnFailure() {
        ZGuardIdempotencyService idem = new ZGuardIdempotencyService(client, properties);

        AtomicInteger runs = new AtomicInteger();
        assertTrue(idem.executeOnce("req:1", 30, runs::incrementAndGet));
        assertFalse(idem.executeOnce("req:1", 30, runs::incrementAndGet));
        assertEquals(1, runs.get());

        assertThrows(IllegalStateException.class, () -> idem.executeOnce("req:2", 30, () -> {
            throw new IllegalStateException("boom");
        }));
        assertTrue(idem.executeOnce("req:2", 30, () -> {
        }), "业务失败后应释放幂等键以允许重试");
    }

    @Test
    void rateLimiterAllowsUpToLimitWithinWindow() {
        ZGuardRateLimiter limiter = new ZGuardRateLimiter(client, properties);

        ZGuardRateLimitResult r1 = limiter.tryAcquire("api:u1", 2, 60);
        ZGuardRateLimitResult r2 = limiter.tryAcquire("api:u1", 2, 60);
        ZGuardRateLimitResult r3 = limiter.tryAcquire("api:u1", 2, 60);
        ZGuardRateLimitResult other = limiter.tryAcquire("api:u2", 2, 60);

        assertTrue(r1.isAllowed());
        assertEquals(1, r1.getRemaining());
        assertTrue(r2.isAllowed());
        assertEquals(0, r2.getRemaining());
        assertFalse(r3.isAllowed());
        assertEquals(2, r3.getLimit());
        assertTrue(r3.getRetryAfterSeconds() >= 1);
        assertTrue(other.isAllowed(), "不同 key 不应互相影响");
    }

    @Test
    void autoConfigurationRegistersGuardBeans() {
        int port = server.getPort();
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        Map<String, Object> props = new HashMap<>();
        props.put("z.cache.enabled", "true");
        props.put("z.cache.host", "127.0.0.1");
        props.put("z.cache.port", String.valueOf(port));
        props.put("z.guard.enabled", "true");
        ctx.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", props));
        ctx.register(ZCacheAutoConfiguration.class, ZGuardAutoConfiguration.class);
        try {
            ctx.refresh();
            assertNotNull(ctx.getBean(ZGuardLockService.class));
            assertNotNull(ctx.getBean(ZGuardIdempotencyService.class));
            assertNotNull(ctx.getBean(ZGuardRateLimiter.class));
        } finally {
            ctx.close();
        }
    }

    private void waitUntilRunning() throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        while (!server.isRunning() && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }
        assertTrue(server.isRunning(), "embedded z-cache server failed to start");
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
