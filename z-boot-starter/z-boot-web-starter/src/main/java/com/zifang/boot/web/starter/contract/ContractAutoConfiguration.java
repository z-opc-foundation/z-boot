package com.zifang.boot.web.starter.contract;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * 核心契约的 Spring 适配装配：
 * <ul>
 *   <li>统一 {@link TraceIdFilter}：业务仓若已声明名为 {@code traceIdFilter} 的过滤器
 *       （如 z-webide）则不重复装配，避免双过滤器互相清上下文；可用
 *       {@code z.boot.web.contract.enabled=false} 整体关闭；</li>
 *   <li>{@link ContractExceptionHandler}：默认关闭，显式配置
 *       {@code z.boot.web.contract.exception-handler.enabled=true} 才装配，
 *       避免压过各仓既有的细粒度异常映射。</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "z.boot.web.contract", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ContractAutoConfiguration {

    public static final String TRACE_FILTER_BEAN_NAME = "zBootTraceIdFilter";
    public static final String EXCEPTION_HANDLER_BEAN_NAME = "zBootContractExceptionHandler";

    @Bean(TRACE_FILTER_BEAN_NAME)
    @ConditionalOnMissingBean(name = {TRACE_FILTER_BEAN_NAME, "traceIdFilter"})
    public FilterRegistrationBean<TraceIdFilter> zBootTraceIdFilter() {
        FilterRegistrationBean<TraceIdFilter> registration = new FilterRegistrationBean<>(new TraceIdFilter());
        registration.setName(TRACE_FILTER_BEAN_NAME);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Bean(EXCEPTION_HANDLER_BEAN_NAME)
    @ConditionalOnMissingBean(name = EXCEPTION_HANDLER_BEAN_NAME)
    @ConditionalOnProperty(prefix = "z.boot.web.contract.exception-handler", name = "enabled",
            havingValue = "true")
    public ContractExceptionHandler zBootContractExceptionHandler() {
        return new ContractExceptionHandler();
    }
}
