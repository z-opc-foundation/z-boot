# z-boot-web-starter —— 指标暴露口径（全组织统一）

> 火车号：**1.1.2**（2026-10-22 · TASK-20261012-001 收口）
> 适用：所有引 `io.github.yuku123:z-boot-web-starter` 的 z-* 应用

## 1. 这一层装了什么

| 件 | 版本供给 | 说明 |
|---|---|---|
| `spring-boot-starter-actuator` | 由 `z-boot-parent` → `spring-boot-dependencies:2.7.18` 唯一下发 | 提供 `/actuator/**` 端点本体 |
| `micrometer-registry-prometheus` | 同上（micrometer **1.9.17**） | 提供 `/actuator/prometheus` 抓取面 |

⚠ **本模块的 pom 里不写 micrometer 的 `<version>`** —— 写了就是第二处分叉。
版本由 z-boot BOM 唯一下发，`MetricExposureTest` 里有两条测试把这条钉住
（pom 里出现 micrometer 的 `<version>` 直接红；容器里解析出来的必须是 1.9.17）。

## 2. 公共标签（common tags）

所有指标自动带三个标签，**不需要应用自己写任何 `management.metrics.tags.*`**：

| 标签 | 取值 | 覆盖方式 |
|---|---|---|
| `app` | `spring.application.name`（缺省 `unknown`） | `z.boot.metrics.tags.app` |
| `instance` | `app` + `-` + 端口；端口没定（`server.port=0` 或未配）时用主机名 | `z.boot.metrics.tags.instance` |
| `env` | 当前激活的 Spring profile（没有激活 profile 时 `default`） | `z.boot.metrics.tags.env` |

实测样本（z-lc-admin，dev profile，端口 18099）：

```
jvm_gc_memory_allocated_bytes_total{app="z-lc-bootstrap",env="dev",instance="z-lc-bootstrap-18099",} 4.205087256E9
```

**为什么标签要装在这一层**：漏装标签的那个服务照常跑、照常健康，只是没人能按
应用/实例/环境把它挑出来 —— 而"这个服务没埋点"和"这个服务挂了"在告警侧长得一模一样，
且漏装**不会有人发现**。

## 3. 暴露面（哪些 actuator 端点走 web）

基线（starter 给的默认）：**`health,info,metrics,prometheus`** —— 四项起步，对齐 z-webide 现状。

优先级从高到低：

1. `z.boot.metrics.exposure.include` —— **本 starter 的统一开关键**。应用要窄化/放宽暴露面走这一处
   （例：`z.boot.metrics.exposure.include=health`）。
2. `management.endpoints.web.exposure.include` —— 应用自己已经声明过暴露面时，**以应用为准，starter 不动它**。
3. 都没有 —— 用上面的四项基线。

> ⚠ **为什么 starter 不覆盖应用已声明的暴露面**：暴露面是应用的安全决定。
> z-opc 就显式只开 `health,info` —— 它的 `ManagementWebSecurityAutoConfiguration` 被 exclude 了，
> actuator 端点没有 Spring Security 兜底，此时多开一个 `beans`/`env` 就等于把内部配置从局域网读出去。
> starter 替应用开端点 = 替应用做决定，所以这条边界由 `AppDeclaredExposureWinsTest` 钉住。
>
> ⇒ **收口后要改暴露面，只改 `z.boot.metrics.exposure.include` 这一处**，别再去各应用里
> 写各自的 `management.endpoints.web.exposure.include` —— 那正是"每个应用一个口径"的原状。

## 4. 应用侧自查

```bash
curl -s localhost:<port>/actuator | jq .          # 暴露了哪几项
curl -s localhost:<port>/actuator/prometheus | head  # 抓取面 + 公共标签
```

## 5. 已知口径差异（收口后仍存在的）

| 应用 | 现状 | 说明 |
|---|---|---|
| `z-opc` | 显式 `management.endpoints.web.exposure.include=health,info` | **应用自己的安全决定**，starter 不覆盖 ⇒ `/actuator/prometheus` 在 z-opc 上仍 404。要开就改 z-opc 那份 properties 的那一行（本卡授权面外，未改） |
| `z-webide` | 显式 `health,info,metrics,prometheus` + `management.metrics.tags.application=z-webide` | 暴露面已对齐；标签名是 `application`（不是本口径的 `app`），且该仓尚未升到 1.1.2 火车 ⇒ 公共标签暂由它自己的配置提供 |

## 6. 相关测试

| 测试 | 钉住什么 |
|---|---|
| `MetricExposureTest` | 容器里装的是 PrometheusMeterRegistry；`/actuator/prometheus` 可达且吐文本；pom 里没有 micrometer 字面版本；解析出的 micrometer 是地板版本 1.9.17 |
| `MetricsCommonTagsTest` | 每条指标都带 `app`/`instance`/`env`；抓取文本里也有这三个标签 |
| `DefaultExposureBoundaryTest` | 应用没表态时的暴露基线 = health/info/metrics/prometheus；beans/env 仍 404 |
| `AppDeclaredExposureWinsTest` | 应用表态了 `management.endpoints.web.exposure.include` 时，starter 不改写它 |
| `ContractAdapterTest` | TraceIdFilter 新建 32hex/续接 W3C traceparent/X-Trace-Id/请求结束清理上下文；ContractExceptions 错误码→HTTP 映射；自动装配默认只装 TraceIdFilter、异常处理器按需开启、应用已有 traceIdFilter 时退让 |

## 7. 核心契约适配（TraceId / 统一错误映射）

装配入口：`com.zifang.boot.web.starter.contract.ContractAutoConfiguration`
（已登记在 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）。

| 件 | 默认 | 说明 |
|---|---|---|
| `TraceIdFilter`（bean `zBootTraceIdFilter`） | 开启 | 最高优先级；优先续接 W3C `traceparent`，其次合法 `X-Trace-Id`（≤64 安全字符），否则新建；上下文落 `TraceContextHolder`（ThreadLocal + MDC），响应写回 `X-Trace-Id`/`traceparent`，finally 清理。应用已有名为 `traceIdFilter` 的 bean（如 z-webide 自有过滤器）时不重复装配 |
| `ContractExceptionHandler`（bean `zBootContractExceptionHandler`） | **关闭** | 配置 `z.boot.web.contract.exception-handler.enabled=true` 开启；fleet 多仓已有自己的 `@RestControllerAdvice`，默认开启会压过既有细粒度映射 |
| `ContractExceptions` | 工具类 | 自有 advice 可直接调用：`BaseException` 取业务码并按 4xx/5xx 语义映射（600/601/602→400，510→500，非 HTTP 业务码→500），`IllegalArgumentException`→400，其他→500 且不泄漏内部细节 |

整体开关：`z.boot.web.contract.enabled=false` 可关闭 TraceIdFilter 装配。

版本口径：本模块编译目标是 z-boot-parent 当前下发的 `z-util-core:1.2.16`
（`TraceContextHolder`/`TraceIds`/`BaseException`/`Result` 在该版本已存在）；
1.2.16 的 traceId 生成器宽度不足 32 hex，`TraceIdFilter` 在新建上下文时强制归一为
W3C 要求的 32 hex traceId / 16 hex spanId，运行期升级到 1.2.23 无需改动。
