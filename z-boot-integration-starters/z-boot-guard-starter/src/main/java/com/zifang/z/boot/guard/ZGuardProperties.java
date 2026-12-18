package com.zifang.z.boot.guard;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 统一防护能力配置（{@code z.guard.*}）。
 */
@ConfigurationProperties(prefix = "z.guard")
public class ZGuardProperties {

    /** 是否启用 guard 服务自动装配。 */
    private boolean enabled = true;

    /** Redis key 统一前缀。 */
    private String keyPrefix = "z:guard:";

    /** 幂等默认过期时间（秒）。 */
    private long idempotencyTtlSeconds = 60;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getKeyPrefix() {
        return keyPrefix;
    }

    public void setKeyPrefix(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public long getIdempotencyTtlSeconds() {
        return idempotencyTtlSeconds;
    }

    public void setIdempotencyTtlSeconds(long idempotencyTtlSeconds) {
        this.idempotencyTtlSeconds = idempotencyTtlSeconds;
    }
}
