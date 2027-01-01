package com.zifang.boot.web.starter.contract;

import com.zifang.util.core.trace.TraceContext;
import com.zifang.util.core.trace.TraceContextHolder;
import com.zifang.util.core.trace.TraceIds;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.UUID;

/**
 * 统一 TraceId 接入过滤器（z-util-core trace 原语的 Spring 适配）。
 *
 * <p>与各业务仓自写过滤器的差别：
 * <ul>
 *   <li>上下文统一落在 {@link TraceContextHolder}（ThreadLocal + SLF4J MDC），日志通过
 *       {@code %X{traceId}} / {@code %X{spanId}} / {@code %X{traceparent}} 直接可见；</li>
 *   <li>优先续接 W3C {@code traceparent} 头（32 hex traceId），保证跨服务链路不断；
 *       其次接受 {@code X-Trace-Id}（≤64 位安全字符）作为 traceId 续接；
 *       都没有才新生成 32 hex traceId；</li>
 *   <li>响应统一写回 {@code X-Trace-Id} 与 {@code traceparent}，前端/上游据此关联排查；</li>
 *   <li>请求结束在 finally 中停止上下文，线程复用时不会串 trace。</li>
 * </ul>
 */
public class TraceIdFilter implements Filter {

    public static final String HEADER_TRACE_ID = "X-Trace-Id";
    public static final String HEADER_TRACEPARENT = "traceparent";

    private static final int MAX_INCOMING_TRACE_ID_LENGTH = 64;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = request instanceof HttpServletRequest ? (HttpServletRequest) request : null;
        TraceContext context = startContext(httpRequest);
        try {
            if (response instanceof HttpServletResponse) {
                HttpServletResponse httpResponse = (HttpServletResponse) response;
                httpResponse.setHeader(HEADER_TRACE_ID, context.traceId());
                if (isW3cTraceId(context.traceId()) && isW3cSpanId(context.spanId())) {
                    httpResponse.setHeader(HEADER_TRACEPARENT, TraceIds.formatTraceparent(context));
                }
            }
            chain.doFilter(request, response);
        } finally {
            TraceContextHolder.stop();
        }
    }

    static TraceContext startContext(HttpServletRequest request) {
        if (request == null) {
            return startNewW3c();
        }
        String traceparent = request.getHeader(HEADER_TRACEPARENT);
        TraceContext parsed = TraceIds.parseTraceparent(traceparent);
        if (parsed != null) {
            return TraceContextHolder.startWith(parsed);
        }
        String incoming = request.getHeader(HEADER_TRACE_ID);
        if (isAcceptableTraceId(incoming)) {
            return TraceContextHolder.startWith(
                    new TraceContext(incoming.trim(), newSpanId16(), null));
        }
        return startNewW3c();
    }

    /**
     * 新建 W3C 宽度的上下文：traceId 32 hex、spanId 16 hex。
     * 兼容 z-util-core 旧版（1.2.16 之前）生成器宽度不足 128/64 bit 的情况，
     * 避免透传出去的 traceparent 被标准接收端判非法而断链。
     */
    static TraceContext startNewW3c() {
        TraceContext ctx = TraceContextHolder.startNew();
        if (ctx.traceId() != null && ctx.traceId().length() == 32 && isHex(ctx.traceId())
                && ctx.spanId() != null && ctx.spanId().length() == 16 && isHex(ctx.spanId())) {
            return ctx;
        }
        TraceContextHolder.stop();
        return TraceContextHolder.startWith(new TraceContext(
                UUID.randomUUID().toString().replace("-", ""), newSpanId16(), null));
    }

    static String newSpanId16() {
        String span = TraceIds.newSpanId();
        if (span != null && span.length() == 16 && isHex(span)) {
            return span;
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    static boolean isW3cTraceId(String value) {
        return value != null && value.length() == 32 && isHex(value);
    }

    static boolean isW3cSpanId(String value) {
        return value != null && value.length() == 16 && isHex(value);
    }

    private static boolean isHex(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!ok) {
                return false;
            }
        }
        return !s.isEmpty();
    }

    static boolean isAcceptableTraceId(String value) {
        if (value == null) {
            return false;
        }
        String v = value.trim();
        if (v.isEmpty() || v.length() > MAX_INCOMING_TRACE_ID_LENGTH) {
            return false;
        }
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.';
            if (!ok) {
                return false;
            }
        }
        return true;
    }
}
