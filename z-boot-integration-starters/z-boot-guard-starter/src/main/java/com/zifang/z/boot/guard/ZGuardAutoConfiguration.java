package com.zifang.z.boot.guard;

import com.zifang.z.cache.client.ZCacheClient;
import com.zifang.z.cache.spring.ZCacheAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 统一分布式锁、幂等、限流自动装配。
 *
 * <p>仅在 z-cache 客户端存在且 {@code z.guard.enabled} 不为 false 时注册服务。</p>
 */
@AutoConfiguration
@AutoConfigureAfter(ZCacheAutoConfiguration.class)
@ConditionalOnProperty(prefix = "z.guard", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(ZGuardProperties.class)
public class ZGuardAutoConfiguration {

    @Bean
    @ConditionalOnBean(ZCacheClient.class)
    @ConditionalOnMissingBean
    public ZGuardLockService zGuardLockService(ZCacheClient client, ZGuardProperties properties) {
        return new ZGuardLockService(client, properties);
    }

    @Bean
    @ConditionalOnBean(ZCacheClient.class)
    @ConditionalOnMissingBean
    public ZGuardIdempotencyService zGuardIdempotencyService(ZCacheClient client, ZGuardProperties properties) {
        return new ZGuardIdempotencyService(client, properties);
    }

    @Bean
    @ConditionalOnBean({ZCacheClient.class, ZGuardLockService.class})
    @ConditionalOnMissingBean
    public ZGuardRateLimiter zGuardRateLimiter(ZCacheClient client, ZGuardProperties properties) {
        return new ZGuardRateLimiter(client, properties);
    }
}
