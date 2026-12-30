# 最终一致性三件套规范（幂等消费 · 可靠投递 · 对账兜底）

> 2026-12-30 立规。**组织不用分布式事务（Seata/TCC/Saga 一律不引入），跨仓数据一致性全部走最终一致性。**
> 依据 CEO 2026-12-30 口径：「我们都用最终一致性」。
>
> 本文档钉的是三件套各自「谁提供、谁消费、怎么判合格」。
> 配套实现已落地：幂等在 z-mq、对账模板在 z-schedule，可靠投递复用两仓既有件。

## 1. 为什么不是分布式事务

- 本组织业务承载形态以**单 JVM all-in-one 为主**（z-opc 承载协作/Agent/交易等域），真正的跨库事务场景极少。
- 已自研 z-mq（重试/死信齐备）+ z-schedule（选主/时间环），最终一致性的运行时底座已经在手。
- 引入事务协调器的复杂度（TC 单点、分支锁、异常事务恢复）远高于把三件套做实。

## 2. 三件套总表

| 件 | 解决什么 | 落点 | 消费方式 |
|---|---|---|---|
| **幂等消费** | 同一业务键的消息被消费两次（重投/重拉/重启） | `z-mq-client` `IdempotentStore` SPI + `z-mq-spring-boot-starter` 自动包装 | `zmq.consumer.idempotent-enabled=true`；生产推荐业务方落库实现 |
| **可靠投递** | 业务落库成功但消息没发出去（发消息与落库不同事务） | **本地消息表**（业务库自建）+ z-schedule 补投任务 + z-mq 发送 | 业务方实现，见 §4 |
| **对账兜底** | 前两件都有漏网率；不一致必须能被发现而不是烂掉 | `z-schedule-core` `ReconcileJobHandler` 模板 | 继承模板实现三个方法，注册成调度任务 |

## 3. 幂等消费（已落地）

### 3.1 用法

```yaml
zmq:
  consumer:
    idempotent-enabled: true          # 默认 false —— 不开不改变行为
    idempotent-expire-millis: 86400000 # 记账有效期，默认 24h
    idempotent-max-entries: 65536     # 进程内账本容量
```

打开后 `@ZmqListener` 方法自动获得「先判后行，失败撤账」包装：

- 同一 `(topic, msgId)` 第二次到达 → 跳过（不调用业务方法）
- 业务方法抛异常 → 撤账，重投时可再次消费
- msgId 认不出 → 放行（fail-open，绝不因判重吞消息）

### 3.2 进程内账本的边界（必读）

默认 `BoundedIdempotentStore` **只活在进程内，重启即清零** ⇒ 重启后短时间内同键可能重复消费。
这是安全方向的误差（重复消费，不是吞消息）。**生产上真正要防重的业务必须落库**：

```java
@Bean
public IdempotentStore idempotentStore() {
    return new IdempotentStore() {
        // 幂等表：UNIQUE KEY(idem_key)，INSERT IGNORE / ON DUPLICATE KEY 判重
        // 过期：expire_at 列，定时清理
        @Override public boolean putIfAbsent(String key, long expireMillis) { /* 落库实现 */ }
        @Override public void remove(String key) { /* 删账 */ }
        @Override public long size() { /* 观测 */ }
        @Override public void clear() { /* 测试用 */ }
    };
}
```

### 3.3 合格判据

- [ ] 开关打开后重复消息确实被拦（看日志 `Duplicate message skipped`）
- [ ] 业务失败后重投能再次消费（撤账生效）
- [ ] 判重存储坏了消费链路不卡死（fail-open）

## 4. 可靠投递（业务方实现，无新组件）

**本地消息表**是唯一推荐口径——业务落库与消息落表在**同一个本地事务**里，天然原子：

```sql
CREATE TABLE outbox_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  biz_key VARCHAR(128) NOT NULL,        -- 业务唯一键（幂等的另一半）
  topic VARCHAR(128) NOT NULL,
  payload TEXT NOT NULL,
  status TINYINT NOT NULL DEFAULT 0,    -- 0 待发 / 1 已发
  created_at DATETIME NOT NULL,
  sent_at DATETIME NULL,
  UNIQUE KEY uk_biz_key (biz_key)       -- 防重复发起
);
```

1. 业务事务里写业务表 + 写 outbox（同事务，原子）
2. z-schedule 注册补投任务：扫 `status=0` 的行 → 发 z-mq → 标 `status=1`
3. 发送必须**幂等可重**：z-mq producer 重试导致重复投递由接收端 §3 幂等兜住
4. 补投任务必须有上限与告警（长期 status=0 的行 = 投递通道故障，报 z-observer）

**合格判据**：业务提交后消息必然可达（最终）——断网/宕机后补投任务能续上。

## 5. 对账兜底（已落地）

继承 `ReconcileJobHandler`（z-schedule-core），实现三个纯读方法 + 一个处置方法：

```java
@Component
public class OrderReconcileHandler extends ReconcileJobHandler {
    @Override protected Map<String, String> loadSource() { /* 本地消息表: biz_key → 内容 */ }
    @Override protected Map<String, String> loadTarget() { /* 下游落库: biz_key → 内容 */ }
    @Override protected boolean resolve(String key, Difference d, boolean dryRun) {
        // dryRun=true 时只记录；MISSING → 幂等补偿（重发/重写）；ORPHAN/MISMATCH → 上报人工
    }
}
```

**纪律（模板已钉死，业务方不要绕）**：

1. **默认 dryRun**——executorParams 不带 `reconcile.apply` 时只读不动数据。新对账任务必须先跑只读观察一个周期，确认差异量级合理后再放开。
2. **对账必须幂等**——同一轮跑两遍结果一样；补偿用幂等键。
3. **一条坏账不拖死整轮**——单条 resolve 抛异常记入未处置，其余继续。
4. **有差异且未处置 ⇒ 任务返回 fail** ⇒ 调度台可见、可接 z-observer 告警。

**合格判据**：人为制造一条漏（删掉目标侧一条），一轮内对账任务能报出来。

## 6. 版本与落地状态

| 组件 | 仓 | 状态 |
|---|---|---|
| IdempotentStore / BoundedIdempotentStore | z-mq z-mq-client | ✅ 已落地（含测试） |
| @ZmqListener 幂等包装 + 配置项 | z-mq z-mq-spring-boot-starter | ✅ 已落地（含测试） |
| ReconcileJobHandler 模板 | z-schedule z-schedule-core | ✅ 已落地（含测试） |
| 本地消息表 | 各业务仓 | 口径见 §4，无新组件 |
| z-boot-parent pin（z-mq 1.3.4 / z-schedule 1.0.8） | z-boot | 已同步抬号（不发 Central，内部 Nexus + 本地 m2） |
