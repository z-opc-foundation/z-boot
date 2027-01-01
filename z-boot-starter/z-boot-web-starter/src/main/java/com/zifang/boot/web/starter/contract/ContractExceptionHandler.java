package com.zifang.boot.web.starter.contract;

import com.zifang.util.core.lang.exception.BaseException;
import com.zifang.util.core.meta.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 基于 {@link ContractExceptions} 的统一异常处理器（按需开启）。
 *
 * <p>默认不装配：fleet 内多个业务仓已有自己的 {@code @RestControllerAdvice}，
 * 无条件装配会与既有细粒度映射冲突。需要启用的应用配置
 * {@code z.boot.web.contract.exception-handler.enabled=true}。</p>
 */
@RestControllerAdvice
public class ContractExceptionHandler {

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<Result<?>> handleBaseException(BaseException e) {
        return ContractExceptions.toResponse(e);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<?>> handleIllegalArgument(IllegalArgumentException e) {
        return ContractExceptions.toResponse(e);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> handleException(Exception e) {
        return ContractExceptions.toResponse(e);
    }
}
