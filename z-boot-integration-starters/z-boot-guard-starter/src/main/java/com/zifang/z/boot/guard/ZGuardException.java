package com.zifang.z.boot.guard;

/**
 * 防护能力执行失败异常（如未获取到锁）。
 */
public class ZGuardException extends RuntimeException {

    public ZGuardException(String message) {
        super(message);
    }

    public ZGuardException(String message, Throwable cause) {
        super(message, cause);
    }
}
