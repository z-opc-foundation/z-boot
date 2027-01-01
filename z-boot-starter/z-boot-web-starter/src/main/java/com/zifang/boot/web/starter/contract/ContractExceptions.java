package com.zifang.boot.web.starter.contract;

import com.zifang.util.core.lang.exception.BaseException;
import com.zifang.util.core.meta.Result;
import org.springframework.http.ResponseEntity;

/**
 * 无框架侵入的异常 -> 统一错误响应映射工具。
 *
 * <p>各业务仓自带 {@code @RestControllerAdvice} 时可直接调用本工具保持 HTTP 语义一致，
 * 无需迁移既有响应信封；需要新接入统一信封的应用可开启
 * {@code z.boot.web.contract.exception-handler.enabled=true} 使用
 * {@link ContractExceptionHandler}。</p>
 *
 * <p>HTTP 映射规则与 z-util-core 的 {@code BaseStatusCode}/{@code ErrorCode} 对齐：
 * 400/401/403/404/405/415/429 等 4xx 原样，5xx 原样（510 业务兜底码除外，映射为 500），
 * 600/601/602 参数类业务码映射 400，其余业务码映射 500；
 * {@link IllegalArgumentException} 视为客户端参数错误回 400。</p>
 */
public final class ContractExceptions {

    private ContractExceptions() {
    }

    public static int httpStatus(Throwable error) {
        if (error == null) {
            return 500;
        }
        if (error instanceof BaseException) {
            return httpStatusForCode(((BaseException) error).getCode());
        }
        if (error instanceof IllegalArgumentException) {
            return 400;
        }
        return 500;
    }

    static int httpStatusForCode(int code) {
        if (code == 600 || code == 601 || code == 602) {
            return 400;
        }
        if (code == 510) {
            return 500;
        }
        if (code >= 400 && code < 600) {
            return code;
        }
        if (code >= 200 && code < 300) {
            return code;
        }
        return 500;
    }

    public static int businessCode(Throwable error) {
        if (error instanceof BaseException) {
            return ((BaseException) error).getCode();
        }
        return httpStatus(error);
    }

    public static String message(Throwable error) {
        if (error instanceof BaseException || error instanceof IllegalArgumentException) {
            String message = error.getMessage();
            return message == null || message.isEmpty() ? "请求处理失败" : message;
        }
        return "服务器内部错误";
    }

    public static ResponseEntity<Result<?>> toResponse(Throwable error) {
        int status = httpStatus(error);
        return ResponseEntity.status(status)
                .body(Result.fail(businessCode(error), message(error)));
    }
}
