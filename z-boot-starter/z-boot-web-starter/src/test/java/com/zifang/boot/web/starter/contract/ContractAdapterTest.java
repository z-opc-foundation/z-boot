package com.zifang.boot.web.starter.contract;

import com.zifang.util.core.lang.exception.BaseException;
import com.zifang.util.core.meta.BaseStatusCode;
import com.zifang.util.core.meta.StatusCode;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import com.zifang.util.core.trace.TraceContextHolder;
import com.zifang.util.core.meta.Result;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContractAdapterTest {

    @AfterEach
    void clearTrace() {
        TraceContextHolder.stop();
    }

    @Test
    @DisplayName("TraceIdFilter: 无入参时生成 32hex traceId、写响应头、请求结束清理上下文")
    void filterGeneratesTraceAndCleansUp() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/ping");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> insideTrace = new AtomicReference<>();
        AtomicReference<String> insideSpan = new AtomicReference<>();

        FilterChain chain = (req, res) -> {
            assertNotNull(TraceContextHolder.current());
            insideTrace.set(TraceContextHolder.current().traceId());
            insideSpan.set(TraceContextHolder.current().spanId());
        };

        new TraceIdFilter().doFilter(request, response, chain);

        assertNotNull(insideTrace.get());
        assertEquals(32, insideTrace.get().length());
        assertEquals(16, insideSpan.get().length());
        assertEquals(insideTrace.get(), response.getHeader(TraceIdFilter.HEADER_TRACE_ID));
        assertTrue(response.getHeader("traceparent").startsWith("00-" + insideTrace.get() + "-" + insideSpan.get()));
        assertNull(TraceContextHolder.current(), "请求结束必须清理上下文，避免线程复用串 trace");
    }

    @Test
    @DisplayName("TraceIdFilter: 合法 W3C traceparent 续接链路并生成新 span")
    void filterContinuesW3cTraceparent() throws Exception {
        String incomingTrace = "4bf92f3577b34da6a3ce929d0e0e4736";
        String incomingSpan = "00f067aa0ba902b7";
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/ping");
        request.addHeader("traceparent", "00-" + incomingTrace + "-" + incomingSpan + "-01");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> insideTrace = new AtomicReference<>();
        AtomicReference<String> insideSpan = new AtomicReference<>();

        new TraceIdFilter().doFilter(request, response, (req, res) -> {
            insideTrace.set(TraceContextHolder.current().traceId());
            insideSpan.set(TraceContextHolder.current().spanId());
        });

        assertEquals(incomingTrace, insideTrace.get());
        assertNotNull(insideSpan.get());
        assertFalse(incomingSpan.equals(insideSpan.get()), "续接链路必须生成新的本段 spanId");
        assertEquals(incomingTrace, response.getHeader(TraceIdFilter.HEADER_TRACE_ID));
    }

    @Test
    @DisplayName("TraceIdFilter: X-Trace-Id 原样续接；非法值丢弃并新建")
    void filterHonorsXTradeIdAndRejectsBadInput() throws Exception {
        MockHttpServletRequest good = new MockHttpServletRequest("GET", "/api/ping");
        good.addHeader(TraceIdFilter.HEADER_TRACE_ID, "web-123");
        MockHttpServletResponse goodRes = new MockHttpServletResponse();
        AtomicReference<String> trace = new AtomicReference<>();
        new TraceIdFilter().doFilter(good, goodRes, (req, res) ->
                trace.set(TraceContextHolder.current().traceId()));
        assertEquals("web-123", trace.get());
        assertEquals("web-123", goodRes.getHeader(TraceIdFilter.HEADER_TRACE_ID));

        MockHttpServletRequest bad = new MockHttpServletRequest("GET", "/api/ping");
        bad.addHeader(TraceIdFilter.HEADER_TRACE_ID, "bad value with spaces");
        MockHttpServletResponse badRes = new MockHttpServletResponse();
        AtomicReference<String> newTrace = new AtomicReference<>();
        new TraceIdFilter().doFilter(bad, badRes, (req, res) ->
                newTrace.set(TraceContextHolder.current().traceId()));
        assertEquals(32, newTrace.get().length());
        assertFalse("bad value with spaces".equals(newTrace.get()));
    }

    @Test
    @DisplayName("ContractExceptions: 错误码/HTTP 语义映射")
    void exceptionMapping() {
        assertEquals(400, ContractExceptions.httpStatus(
                new BaseException(BaseStatusCode.PARAM_VALID_EXCEPTION)));
        assertEquals(401, ContractExceptions.httpStatus(new BaseException(BaseStatusCode.UN_LOGIN)));
        assertEquals(429, ContractExceptions.httpStatus(new BaseException(BaseStatusCode.TOO_MANY_REQUESTS)));
        assertEquals(500, ContractExceptions.httpStatus(new BaseException(BaseStatusCode.FAIL)));
        assertEquals(400, ContractExceptions.httpStatus(new IllegalArgumentException("x")));
        assertEquals(500, ContractExceptions.httpStatus(new RuntimeException("boom")));

        StatusCode notFound = custom(404, "资源不存在");
        ResponseEntity<Result<?>> resp = ContractExceptions.toResponse(new BaseException(notFound));
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals(404, resp.getBody().getCode());
        assertEquals("资源不存在", resp.getBody().getMessage());

        StatusCode biz = custom(1001, "配额不足");
        ResponseEntity<Result<?>> bizResp = ContractExceptions.toResponse(new BaseException(biz));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, bizResp.getStatusCode());
        assertEquals(1001, bizResp.getBody().getCode());
        assertEquals("配额不足", bizResp.getBody().getMessage());

        ResponseEntity<Result<?>> hidden = ContractExceptions.toResponse(new RuntimeException("内部细节"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, hidden.getStatusCode());
        assertEquals("服务器内部错误", hidden.getBody().getMessage());
    }

    private static StatusCode custom(int code, String message) {
        return new StatusCode() {
            @Override
            public int getCode() {
                return code;
            }

            @Override
            public String getMessage() {
                return message;
            }
        };
    }

    @Test
    @DisplayName("自动装配: 默认只装 TraceIdFilter，异常处理器按需开启")
    void autoConfigurationDefaults() {
        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ContractAutoConfiguration.class))
                .run(context -> {
                    assertThat(context).hasBean(ContractAutoConfiguration.TRACE_FILTER_BEAN_NAME);
                    assertThat(context).doesNotHaveBean(ContractAutoConfiguration.EXCEPTION_HANDLER_BEAN_NAME);
                });

        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ContractAutoConfiguration.class))
                .withPropertyValues("z.boot.web.contract.exception-handler.enabled=true")
                .run(context -> assertThat(context).hasBean(ContractAutoConfiguration.EXCEPTION_HANDLER_BEAN_NAME));

        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ContractAutoConfiguration.class))
                .withPropertyValues("z.boot.web.contract.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(ContractAutoConfiguration.TRACE_FILTER_BEAN_NAME);
                    assertThat(context).doesNotHaveBean(ContractAutoConfiguration.EXCEPTION_HANDLER_BEAN_NAME);
                });
    }

    @Test
    @DisplayName("自动装配: 应用已声明 traceIdFilter 时不重复装配，避免双过滤器清上下文")
    void autoConfigurationBacksOffWhenAppDeclaresTraceIdFilter() {
        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ContractAutoConfiguration.class))
                .withBean("traceIdFilter", Object.class, Object::new)
                .run(context -> assertThat(context)
                        .doesNotHaveBean(ContractAutoConfiguration.TRACE_FILTER_BEAN_NAME));
    }
}
