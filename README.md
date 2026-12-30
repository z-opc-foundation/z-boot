# z-boot

> **2026-11-17 注意**：`z-camuda` 已退役归档（GitHub archived=true，流程引擎功能由 z-wf-admin 兼容层承接）。本文及 `_doc/` 中残留的 z-camuda 引用（fleet 说明/撤钉记录/坐标清单等）均为当时状态；`gen_train_bom.py` 的 FAMILIES 表等机器数据未动。

> **Spring Boot Starter 聚合仓 + 版本权威（火车制）**
> 唯一消费入口 `z-boot-parent`（地板 + 接入面 + 自家 starter 全在内），一行 parent 一行依赖

[![Maven Central](https://img.shields.io/badge/Maven%20Central-1.1.2-blue?logo=apache-maven)](https://central.sonatype.com/search?q=g:io.github.yuku123+a:z-boot*)
[![License](https://img.shields.io/license/MIT-green)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8%2B-orange)](https://openjdk.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.x-6DB33F)](https://spring.io)

---

## 🔥 2026-10-08 火车制重构（当前拓扑，先读这节）

CEO 裁定的拓扑重构，取代 1.0.19～1.0.26 的「floor + fleet + parent + 22 starter 四层字面」形状：

| | 旧（≤1.0.26） | 新（火车制，1.1.0 起） |
|---|---|---|
| 第三方地板 | `z-boot-dependencies` 独立 BOM（155 条） | **内化进 parent** 的 DM（逐字搬运），文件夹退役 |
| 兄弟仓版本 | `z-boot-fleet` 独立 BOM（25 格 / 193 条） | **删除**。接入面 79 条 client 坐标 pin 进 parent DM（parent DM 现读）；client 字面由脚本写进 starter |
| 消费者旋钮 | parent 号 +（fleet 经 parent） | **一个火车号**：`z-boot.version` == parent `<version>` |
| starter 版本 | starter 群单独火车（1.0.25） | **跟 parent 同号**，client 字面版本挂 starter 里 |
| server/部署件 | （不在链上） | 照旧不在链上——部署版本是部署侧自己的字面号 |
| 版本抬号动线 | 五处字面同抬 + 22 件陪发 + fleet 单发 | `gen_train_bom.py --write` 一条命令；发布按整列火车 root→parent→starter→integration |

- 消费者升级动线：常规 = 抬 `<parent>` 号一行；提前尝鲜 = 本仓 DM 写 client 直接条目覆盖，火车到了撤掉。
- 真源 = `gen_train_bom.py` 的 **FAMILIES 表**（25 族）；接入面按「被跨仓真实声明」机械现算 —— 跨仓声明会随兄弟仓变动漂，故
  **本 README 只钉 parent DM 的现读条数**、不冻结跨仓侧数字；新跨仓声明无族 ⇒ 脚本报警。generator 从 `git HEAD` 读模板输入，重放幂等。
- `z-boot-fleet:1.0.1-1.0.4` / `z-boot-dependencies:1.0.15-1.0.20` 在 Central **永久在架**，
  迁移未完成的消费方照常解析；迁移完成 = 消费者 `<parent>` 抬到 1.1.2。

---

## 📋 基本信息

| 字段 | 值（全部现测于磁盘 pom 与 repo1） |
|------|-----|
| **仓库** | `z-boot` — Spring Boot Starter 聚合仓 + 唯一版本权威（火车制） |
| **groupId** | `io.github.yuku123` |
| **当前发行** | 消费入口 `z-boot-parent:1.2.4`（内含地板 139 + 接入面 pin 114 + 自家 starter 22 格；2026-10-31 收族版：z-agent/z-agent-kernel/z-ctc/z-kb/z-mcp/z-mist/z-mq/z-msg/z-oss/z-skill/z-util 11 族抬到已发布版）· 火车 = 22 个 starter/聚合器全 `1.2.1` · 根 `z-boot:1.0.19`（发布用 parent，恒不重发）。退役件 `z-boot-dependencies:1.0.20` / `z-boot-fleet:1.0.4`（Central 在架，无消费者应再指它们） |
| **父项目（磁盘）** | `z-boot-parent` 的 `<parent>` = 根 `z-boot:1.0.19`；聚合器与 starter 的 `<parent>` = 各自聚合器 `1.2.1`；starter 的 DM = 单条 `import z-boot-parent:1.2.4` |
| **消费入口（对外）** | 使用方一行 `<parent>io.github.yuku123:z-boot-parent:1.2.4</parent>`，依赖零 `<version>` |
| **默认端口** | 无 —— 本仓是版本权威 + 聚合层，不启进程、不设端口 |
| **运行口径** | Java 8（全组织 1.8）· Spring Boot **2.7.18** |
| **最近更新** | 2026-10-08（火车制重构） |

---

## 🚀 5 分钟接入

### 方式零：把 z-boot-parent 当 `<parent>`（1.0.19 引入、现统一继承当前火车号 `1.1.2`，各仓这么做）

```xml
<parent>
    <groupId>io.github.yuku123</groupId>
    <artifactId>z-boot-parent</artifactId>
    <version>1.1.2</version>
</parent>

<groupId>com.example</groupId>
<artifactId>my-module</artifactId>
<version>1.0.0</version>
```

**这一行就是全部**。它**自带**第三方地板与兄弟仓权威表（2026-10-08 火车制拓扑：
`z-boot-dependencies` / `z-boot-fleet` 两个文件夹随那班车退役，两段内容都并进了 parent 自身），
再加上自己 `<dependencyManagement>` 里的 22 条 `z-boot-*` 自家 starter/base（版本键
`${z-boot.version}` = `1.1.2`，与本 parent 同一次发行），
还顺带下发 Java 8 的 `pluginManagement`（compiler `-parameters` / surefire / jar / resources /
spring-boot 插件版本，surefire 钉 2.22.2）。于是依赖一律不写 `<version>`：

```xml
<dependencies>
    <dependency>
        <groupId>io.github.yuku123</groupId>
        <artifactId>z-util-core</artifactId>          <!-- parent 下发（${z-util.version}） -->
    </dependency>
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-lang3</artifactId>        <!-- 地板下发 → 3.18.0 -->
    </dependency>
    <dependency>
        <groupId>io.github.yuku123</groupId>
        <artifactId>z-boot-web-starter</artifactId>    <!-- 只有 parent 这条路能拿到版本 -->
    </dependency>
</dependencies>
```

> 判据是**干净机器实测**（2026-09-26 对 1.0.21 发布件那次），不是本机 `~/.m2`：用一个全新的 localRepository、只指 repo1，
> 当时那份 1.0.21 的 pom 能解析出 `z-util-core 1.0.14 / z-cache-client 1.3.6 / commons-lang3 3.18.0 /
> netty 4.1.138.Final / z-boot-web-starter 1.0.21`，产物 class-file **major 52**。

> ⚠ 自家 starter 的版本键必须是**字面 property** `<z-boot.version>`，不能照 c2f 那样写
> `${project.version}`：`flatten` 在这里是 `resolveCiFriendliesOnly`，它只解 `${revision}` 那一组，
> `${project.version}` 会原样发出去，由**消费方**自己的模型来插值 —— 实测把消费方版本（`9.9.9-PROBE`）
> 填进 `z-boot-web-starter`，repo1 404。

### 方式一：只 import BOM（不给 `<parent>`，比如它已经有别的 parent）—— **退役路径**（两份 BOM 已随 2026-10-08 火车制退役，Central 永久在架，未迁移的消费方可照用）

```xml
<!-- 1. 引入 z-boot-dependencies BOM —— 它只锁第三方版本 -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.github.yuku123</groupId>
            <artifactId>z-boot-dependencies</artifactId>
            <version>1.0.20</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        <!-- 1.0.19 起再加这一条：兄弟仓 z-*（z-cache/z-mq/z-llm/…）的版本格在 z-boot-fleet 里，
             不在地板 BOM 里。想直接写 `io.github.yuku123:z-cache-spring-boot-starter` 而不经
             z-boot-*-starter 的消费者，没有这条就一条版本约束都拿不到。fleet 最后发布版本 = 1.0.4（已退役）。 -->
        <dependency>
            <groupId>io.github.yuku123</groupId>
            <artifactId>z-boot-fleet</artifactId>
            <version>1.0.4</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<!-- 2. 引入 starter —— 走这条"纯 import"的路时 version 必须自己写：两份 BOM 都不管 z-boot-* 坐标。
     不写版本的唯一路子是方式零（把 z-boot-parent 当 <parent>），版本在那 22 条里。 -->
<dependencies>
    <!-- 基础能力 -->
    <dependency>
        <groupId>io.github.yuku123</groupId>
        <artifactId>z-boot-web-starter</artifactId>
        <version>1.1.2</version>
    </dependency>
    <dependency>
        <groupId>io.github.yuku123</groupId>
        <artifactId>z-boot-datasource-starter</artifactId>
        <version>1.1.2</version>
    </dependency>

    <!-- L3 中间件 (一行 import 一个) -->
    <dependency>
        <groupId>io.github.yuku123</groupId>
        <artifactId>z-boot-cache-starter</artifactId>
        <version>1.1.2</version>
    </dependency>
    <dependency>
        <groupId>io.github.yuku123</groupId>
        <artifactId>z-boot-mq-starter</artifactId>
        <version>1.1.2</version>
    </dependency>
    <dependency>
        <groupId>io.github.yuku123</groupId>
        <artifactId>z-boot-rpc-starter</artifactId>
        <version>1.1.2</version>
    </dependency>
</dependencies>
```

> ⚠ **"starter 不写 version、由 BOM 锁"这条在纯 import 的路上是错的，实测证伪**（2026-09-26 在 **1.0.15** 发布件上复测）：
> 拿一个只 import `z-boot-dependencies:1.0.15` 的干净 pom 声明无版本的 `z-boot-web-starter`，
> Maven 直接拒绝读项目 ——
> `'dependencies.dependency.version' for io.github.yuku123:z-boot-web-starter:jar is missing`；
> 同一份 pom 补上 `<version>1.0.15</version>` 才 `BUILD SUCCESS`（树里读到 `z-boot-web-starter:jar:1.0.15:compile`）。
> 原因见下面「第三方版本权威（BOM）」：这份 BOM 里 `z-boot-*` 坐标 **0 条**——1.0.16 复测仍是 0 条
> （逐条解析 repo1 的 `z-boot-dependencies-1.0.16.pom`：132 条受管项里 `z-boot-*` 0 条、
> `io.github.yuku123` 只有 3 条且全在 BOM 里，那条"import BOM 就不用写 version"的路**从来没通过**）。
> 现网消费者（如 `z-opc/pom.xml:455-458`）也正是自己钉 `<version>` 的。
> **1.0.19 起这句话要收窄**：`z-boot-dependencies`（第三方 155 条，`io.github.yuku123` **0 条**）和
> `z-boot-fleet`（兄弟仓 175 条，`z-boot-*` **0 条**）加在一起仍然锁不到 z-boot 自家 starter ——
> 那 24 条只在 **`z-boot-parent`** 的 `<dependencyManagement>` 里（实测：floor dm 155 条 / yuku 0，
> fleet dm 175 条 / yuku 175，parent dm 24 条 / yuku 24，三处都无一条缺 `<version>`）。
> 尺口径：剥掉 XML 注释后按 Maven 的方式数 `<dependency>` 条目，同一把尺量 repo1 上 1.0.19 那份
> 发布件得到 156 条（字面 109 / property 42 / import 5），量 1.0.20 得 155 条 —— 少的那一条正是
> `8a847be` 撤掉的 `io.prometheus:simpleclient` 直接条目。
> 所以"零 version"要靠 parent，不靠 BOM；1.0.19 之前的仓全是自己钉 version 的，迁移见下面「消费模型」。

`application.yml`:

```yaml
z:
  cache:
    enabled: true        # z-cache 的闸：无 matchIfMissing ⇒ 不写这行就不装配
    host: localhost
    port: 6379           # = ZCacheProperties 里 port 的默认值（示例写默认值，别照抄某个环境的端口）
  rpc:
    enabled: true        # z-rpc 是 matchIfMissing=true（默认开），这行写不写都开
    port: 20880          # = z-rpc 里 port 的实测默认值
```

```java
@SpringBootApplication
public class App { public static void main(String[] args) { SpringApplication.run(App.class, args); } }
```

启动后 `z.cache.*` 和 `z.rpc.*` 会自动装配（按 `enabled=true` 触发）。

### 方式二：外部开发者（直接用单个 starter）

```xml
<dependency>
    <groupId>io.github.yuku123</groupId>
    <artifactId>z-boot-cache-starter</artifactId>
    <version>1.1.2</version>
</dependency>
```

---

## 📦 已发布到 Maven Central 的所有模块

> groupId: `io.github.yuku123` · **29 个坐标**（2026-09-29 那一轮的发版读数，`repo1_census.py` 现跑）
> - **26 个走 `1.0.21`**：消费入口 `z-boot-parent` + 两个聚合器 `z-boot-starter` /
>   `z-boot-integration-starters` + 3 个基础件（`z-boot-base` / `z-boot-web-starter` /
>   `z-boot-datasource-starter`）+ 20 个集成 starter
> - 三格各走自己的节奏：根 `z-boot:1.0.19`（`1.0.20` / `1.0.21` 实测 **404**，且没有任何磁盘 pom 指它）、
>   地板 `z-boot-dependencies:1.0.20`、兄弟权威 `z-boot-fleet:1.0.2`
> - 逐件回读 repo1 的 `maven-metadata.xml` `<release>`：`z-boot`=1.0.19、`z-boot-dependencies`=1.0.20、
>   `z-boot-fleet`=1.0.2、`z-boot-parent`=1.0.23、`z-boot-web-starter`=1.0.22、`z-boot-llm-starter`=1.0.22
>   （`lastUpdated` 全在 2026-09-29；fleet 是脚本产物、版本节奏与 z-boot 发行无关，抬兄弟仓那一格只需重发这一个文件夹）
>
> **1.0.19 那一轮（2026-09-28）做了两件事**：
> 1. **补发**：1.0.19 原本是**半发状态**——20 个集成 starter 停在 1.0.18，因为它们的 pom 里
>    `import z-boot-fleet:1.0.0` 是按字面版本写死的，而 fleet 1.0.0 当时从来没上过 Central
>    （✅ 这一格后来补上了：repo1 的 `z-boot-fleet` 现有 `1.0.0` / `1.0.1` / `1.0.2` 三格，现值 **1.0.2**）。
>    本机看不出来（`~/.m2` 里有本地 install），干净机器上直接 `Non-resolvable import POM`。
>    发布顺序因此固定为 root→deps→**fleet**→**parent**→starter→integration。
> 2. **新增消费入口 `z-boot-parent`**（上面「方式零」）。
>
> **1.0.20 / 1.0.21 这两轮（2026-09-29）只做抬号，拓扑一行没动**（根仍无 `<modules>`，每个文件夹照旧
> 独立可发）：地板 `z-boot-dependencies` 1.0.19→**1.0.20**（`<spring-boot.version>` 2.7.12→**2.7.18**、
> 撤掉那条按坐标钉死的 `io.prometheus:simpleclient=0.8.1`，见下面「消费模型」那一刀）、
> `z-boot-fleet` 1.0.0→**1.0.1**（25 格 / **175** 条，`gen_fleet_bom.py` 重算）、1.0.1→**1.0.2**（`cd3cfea`，**只抬了 fleet 自身、20 个 starter 与 parent 未跟**，见上面「抬号只做了一半」）、
> `z-boot-parent` 与两个聚合器、3 个基础件、20 个集成 starter 全部→**1.0.21**。
>
> 判据（1.0.19 那轮 2026-09-28 23:17 现跑，日志 `/tmp/zbp-live-test.log`；尺已进仓
> `_doc/003_script/repo1_census.py`，现跑 `python3 _doc/003_script/repo1_census.py`）：
> 坐标清单**机械取自磁盘 pom**（根 + 4 个独立工程 + 两个聚合器及其 active `<module>`，注释掉的
> `z-tool-webide-spring-boot-starter` 不算），逐件对 repo1 发 ranged GET ⇒
> **98 件（29 pom + 23 主 jar + 23 sources + 23 javadoc）全部 200/206，对应 `.asc` 98 件同样全数在**；
> 对比 1.0.17 那轮的 84 件 —— 多出的正是那 6 个只有 `package-info.java` 占位类的 starter
> （llm/mcp/skill/agent/bot/agent-proxy）的 sources/javadoc，`--bundle` 的
> `bundle_audit` 按坐标点四件齐之后才补齐的。
> 1.0.21 这一轮同一把尺复测：29 个 pom 全部 206（含三格独立版本
> `z-boot:1.0.19` / `z-boot-dependencies:1.0.20` / `z-boot-fleet:1.0.2`），抽样的
> `z-boot-{msg,schedule,agent-proxy,llm,web}-1.0.21` 与 `z-boot-base-1.0.21` 的
> jar/sources/javadoc 三件套也全 206。
> 另跑一次**干净消费者**验证：全新 localRepository、单一仓库源（日志里 534 次 Downloading 全部来自
> `repo1-direct`，零本机件），pom 里只写 `<parent>io.github.yuku123:z-boot-parent:1.2.4</parent>`
> 加三条**不带 version** 的依赖 ⇒ `BUILD SUCCESS`（13:16 min），读到 `z-util-core 1.0.13`、
> `z-cache-client 1.3.5`、`z-boot-web-starter 1.0.19`、`z-boot-cache-starter 1.0.19`、
> `commons-lang3 3.18.0`、`netty 4.1.138.Final`，产物 `demo.Hello` 的 class-file **major 52**
> （Java 8 口径是从 repo1 那份 parent 的 `pluginManagement` 下发的）。
> ⚠ 上面那串面值是 **1.0.19 那一刻**父链下发的读数；继承抬到 `z-boot-parent:1.2.4` 之后同一组
> 坐标的现值是 `z-util-core 1.0.14` / `z-cache-client 1.3.6` / `z-boot-web-starter 1.0.21`
> （逐个按 repo1 发布件回读，不是跑出来的；`commons-lang3 3.18.0`、`netty 4.1.138.Final` 两格没动）。
> repo1 上那份 parent pom 实测还带着 `<build><pluginManagement>` 6 个插件和 14 条 `<properties>`
> （`z-boot.version=1.0.19` / `z-boot-fleet.version=1.0.0` 都在），所以 DM 里那些 `${...}` 由
> parent 自己的 properties 落地 —— 这就是"flatten 在这里不能用 `oss`"那两条字面量的实证。
> 现在 repo1 上那份 `z-boot-parent-1.0.21.pom` 里对应的是 `<z-boot.version>1.0.21` /
> `<z-boot-fleet.version>1.0.1`，同一形状。
>
> 下面这段是**上一轮 1.0.17 的普查记录（历史读数，原样保留）**：
> 共 **27 个坐标**（`Finished at: 2026-09-27T15:00:56+08:00`，
> 见 `~/.cache/zboot-1017/deploy-1017.log`，deploymentId `5c4474f5-9862-4ded-aa98-0c200a4367e5`）。
> **1.0.17 的发版目的**：把仓内已经抬过、对外还欠着的 L3 pin 一次兑现。尺（`~/.cache/zboot-1016/pin-fork-check.py`
> 的分类器，驱动 `~/.cache/zboot-1017/fork_for_version.py`）逐版本量出来是
> **1.0.15 分叉 8 格 → 1.0.16 分叉 7 格 → 1.0.17 分叉 0 格**（`fork-by-version.receipt`；
> 这轮新关的两格是 `z-boot-llm-starter` 0.1.4→**0.1.5**、`z-boot-skill-starter` 0.1.2→**0.2.0**）。
> 发布判据 = `~/.cache/zboot-1017/repo1-verify.sh` 15:24:17–15:28:54 那一次运行（读数
> `repo1-1017.receipt`，末行 `FAILS=0`）：分母机械取自本次 staging（27 pom + 23 主 jar + 17 sources
> + 17 javadoc = **84 件**，`.asc` 同为 84），要求每件 repo1 200 **且 md5 与上传字节逐字节同**
> ⇒ **84/84**；`.asc` **84/84 验签通过**（不抽样）；再钉住发版目的那一格：
> `z-boot-llm-starter-1.0.17.pom` 里 `z-llm-starter` = **0.1.5**、父 pom 的 `<z-llm.version>` = **0.1.5**。
> ⚠ 这支尺的牙是**注入量出来的**：拿 staging 的一份真拷贝、把 `z-boot-llm-starter-1.0.17.pom`
> 换成 1.0.16 的字节重跑，A 当场点名该件 `repo1=cee15bfa… 本地=d374437b…` 并报 `83 ≠ 84`、
> C 也拒把它当被签件（`FAILS=4`，日志 `ctrl-inject.log`）——"84/84 相同"不是空跑出来的。
> 同步期实测：上传完 15:00:56 → 首个坐标 200 是 **15:08:26**（轮询 `wait-1017.log`，约 7.5 分钟），
> 而 84 件全 200 要到 15:15 之后那次普查才成立 ⇒ 轮询要落盘，别只看第一支 200。
>
> 下面这段是**上一轮 1.0.16 的普查记录（历史读数，原样保留）**：
> 全量普查（`~/.cache/zboot-1016/census2.py`，日志 `census2-1016.log` 22:28:12 收尾）：分母不是手敲的清单，
> 是本机 `target/central-staging/io/github/yuku123` 里那 **84 个**
> `.pom`/`.jar` 文件（27 pom + 23 主 jar + 17 sources + 17 javadoc，日志里按这四类各出一行分母），
> 逐个从 repo1 下回来比 md5 ⇒
> **84/84 字节相同、0 不一致、0 非 200**；`.asc` 也是 84 个（27 pom.asc + 57 jar.asc），即每个 pom/jar 都带签名。
> ⚠ 第一版普查是 bash 写的，它打印出 `jar: 58/57`（计数串味）——**这种"分母自己都不自洽"的读数不能当账**，
> 所以换成按类分组、每类各报一条的 python 尺，并按类核到 27/23/17/17。
> 阳性对照：拿 repo1 的 **1.0.15** 父 pom 去比本机 1.0.16 的 staging 字节，尺当场判"不同"
> （`8de3f182…` vs `eec689f2…`），所以那 84 个"相同"不是空跑。
> ⚠ "上传完"到"repo1 全 200"之间有一段没有 SLA 的同步期：1.0.16 实测 ~6 分钟（21:37:57 首次 27/27 = 200，
> 那次轮询只留在终端、没落盘）、1.0.15 是 13 分钟、1.0.14 是 51 分钟 ⇒ **别拿 `BUILD SUCCESS` 当"已可见"，
> 也别拿任何一次的分钟数当承诺**，判发布只认 repo1 回读。
> 计数 = 全仓 26 条 active `<module>`（根 3 + `z-boot-starter` 3 + `z-boot-integration-starters` 20）
> + 顶层 `z-boot` 自身，其中 `z-boot` / `z-boot-starter` / `z-boot-integration-starters`
> / `z-boot-dependencies` 4 个是 pom-only，所以 jar 数 = 27 − 4 = 23；sources / javadoc 各只有 17 份，
> 少的 6 份正是「核心能力」那节点名的 6 个只有 `package-info.java` 占位类的 starter
> （llm/mcp/skill/agent/bot/agent-proxy））

### 基础 starter (3 个)

| 模块 | 说明 |
|---|---|
| `z-boot-base` | Log4j2 门面 + ApplicationModuleDescription 接口 |
| `z-boot-web-starter` | Spring Web + Log4j2 + z-meta 自研 OpenAPI/UI 自动装配 |
| `z-boot-datasource-starter` | Druid + MyBatis-Plus + mysql + 多数据源 |

### 唯一不聚合 L3 的集成 starter (1 个)

| 模块 | 说明 |
|---|---|

### z-boot-* 聚合 starter（19 个，一行 import 一个 L3）

> **"聚合的 L3 坐标"和"版本"两列都不是手抄的**：现版整列按 repo1 上 **1.0.21 发布件 pom** 逐件回读
> （`z-boot-*-starter-1.0.21.pom` 里 flatten 已把 `${z-*.version}` 展开成字面量，脚本机械抽
> `io.github.yuku123` 直接依赖、剔掉那条 `z-boot-fleet` import），19/19 与 fleet 1.0.1 的
> `<z-*.version>` 面值逐格一致。
> "聚合的 L3 坐标"同一把尺抽出，所以这些 `<module>` 全在这 19 行（最早的旧表只列了 10 行）。
>
> ℹ️ **2026-10-06 起 `z-boot-jackson-starter` 已删除**：这 19 个聚合 starter 不再是唯一的例外，
> 当时的第 20 个（Jackson 全局配置，抽取 0 条）已内化进 `z-boot-starter/z-boot-web-starter`
> ——见下面「web-starter 的洞」。
> 真源链条：`gen_fleet_bom.py` 的 `FAMILIES` → `z-boot-fleet/pom.xml`（25 格 / 193 条）→ 每个 starter
> `import z-boot-fleet:1.0.1` → 发布件 pom 里的字面量；抬号 = 重跑脚本 + 连 starter 一起重发。
> 1.0.18 及以前的真源是 `z-boot/pom.xml` 的 `<z-*.version>`（经 `z-boot-integration-starters/pom.xml`
> 的 `<dependencyManagement>` 下发 36 行）—— 那两个东西现在都没了。
>（2026-09-27 那一轮就是靠尺抓出两格没跟上：`z-boot-llm-starter` 表里还写 0.1.4、
> `z-boot-skill-starter` 还写 0.1.2，而 property 早已是 0.1.5 / 0.2.0。）
>
> ✅ **"仓内 property"和"repo1 上已发布件里的 pin"是两个事实**，这条分叉在 **1.0.17 已归零**：
> `~/.cache/zboot-1016/pin-fork-check.py` 对 repo1 的 1.0.17 发布件逐行读回，19 行里
> **T 文档漂 0 / F 分叉 0 / 取不到 0**（读数 `~/.cache/zboot-1017/fork-by-version.receipt`，15:2x）。
> 分叉名单（0）：
> 上面那行不是说明文字，是尺的**输入**：它按"模块名 → `${z-<模块>.version}`"机械推 property、
> 逐行去 repo1 拉**当前 revision** 的发布件对账，要求**实测分叉集正好等于声明名单**——
> 多一格（新分叉没声明）或少一格（分叉被发布收掉了却没撤声明）都判红。
> ⚠ **声明行会烂掉，而且烂得很安静**：1.0.16 那阵子它写的是 5 格，而尺今天同一套分类器
> 对准 1.0.16 的发布件量出来是 **7 格**（1.0.15 是 8 格）——多出的两格是 09-26 之后抬的
> `z-llm` 0.1.4→0.1.5、`z-skill` 0.1.2→0.2.0，抬 property 的人没回读声明行，于是"仓内改了、
> 对外没兑现"这件事只在尺的 F 判红里现形。⇒ **抬任何一格 `<z-*.version>` 之后必须跑这支尺**，
> 别指望表格里那行快照自己更新。
> 它自己也有两支阳性对照（同一次运行内）：表里塞一个 `9.9.9` 必须判 T 红；
> 换 1.0.15 的发布件跑同一套必须报出非空分叉（实测 8 格）——证明分类器不是瞎的。
>
> **"哪 5 格落后"也不是手点的**：`~/.cache/zboot-1016/latest-census.py` 把上面 19 行的每个 L3 坐标
> 都拉一次 repo1 `maven-metadata.xml`，拿 property 值和 `<latest>`**以及** `<versions>` 里的最大值各比
> 一遍（Central 的 `<latest>` 语义是"最后部署"而不是"版本号最大"，两个都算才不被它骗）。
> 2026-09-26 23:15 实测：19 个坐标里 **5 格 LAG**（z-config 1.0.7→1.0.8、z-cache 1.3.1→1.3.5、
> z-mq 1.2.0→1.2.1、z-gw 1.0.1→1.0.3、z-vector 1.0.1→1.0.3）、0 格 AHEAD、`<latest>` 与最大值 0 处分歧；
> 抬后复跑 `LAG 0`。那把尺同样自带一支对照（把 z-cache 退回 1.3.1 必须重新出现在 LAG 名单里——
> 否则"落后 0 条"和"尺看不见落后"是同一个输出）。原始读数留档
> `~/.cache/zboot-1016/latest-census.receipt`（含 metacache 逐文件 mtime，23:15:07–23:15:32 抓完）。
> ⚠ **2026-09-27 15:2x 复跑时这把尺自己露了馅**：它取 `maven-metadata.xml` 是
> `if not 缓存文件存在: 才 curl`，于是 09-26 23:15 的快照被当成"repo1 最新"一直复用——
> 当场报 `z-llm-starter <latest>=0.1.4`（真值已是 0.1.5，artifact 早就能 200 下载）、
> `z-skill-starter <latest>=0.1.2`（真值 0.2.0），把两格正确的 property 判成 **AHEAD**。
> 这是"缓存把没量伪装成量过"，朝**看不见**的方向坏。修成每次真拉、并把每份 metadata 的
> `<lastUpdated>` 打进读数当归因；修后实测 **LAG 0 / AHEAD 0 / `<latest>`≠max 0**、
> CTRL（把 z-cache 退回 1.3.1）仍如期报出 1 格 LAG，留档 `~/.cache/zboot-1016/latest-census-1017.receipt`
> （陈旧现场归档在 `~/.cache/zboot-1016/metacache-stale-0926/`，19 份文件 mtime 全在 09-26 23:15）。
> ⚠ 只有 `maven-metadata.xml` 这类**可变**文档要禁缓存；发布件 pom/jar 在 Central 上不可变，
> `pin-fork-check.py` 那种"下过就不重下"是对的，别顺手把两边一起改。
>
> ⚠ **旧表有两列不可信，已按实测改写**（2026-09-26）：
> - **「默认端口」列删掉了**：各 L3 的 `Z*Properties` 里 `port` 默认值实测是 cache **6379** /
>   vector **6334** / graph **8090** / rpc **20880**，旧表写的 16379 / 8182 / 9888 / 9000 / 9876 / 18086
>   在任何 `Properties` 里都找不到出处；z-boot 这层也不设端口，列留着只会制造第二个"看起来对"的数字。
> - **「启用开关」列原来全表统一写 `z.{pkg}.enabled=true`，实测 19 行里没有一行完全符合**：命名有三种
>   （`z.cache` / `zmq` / `z-msg`）、默认态两种（`matchIfMissing=true` 是**默认开**，不是旧文档说的"默认 false"）、
>   还有 4 行的开关压根不叫 `enabled`（oss 看 `oss.provider`、schedule 看 `z.base.db.schedule.disabled`、
>   vector 看 `zvector.server.auto-start`）或根本没有开关（ctc / bot / agent-proxy 全仓 `@ConditionalOnProperty` 0 命中）。

| 模块 | 聚合的 L3 坐标 | 版本（repo1 `1.0.22` 发布件字面量；⚠ 这批发布件 import 的仍是 fleet **1.0.1**，见上面「抬号只做了一半」） | L3 侧启用条件（各仓 HEAD 实测 `@ConditionalOnProperty`） |
|---|---|---|---|
| `z-boot-config-starter` | z-config-spring-boot-starter | `${z-config.version}` = 1.0.9 | `z.config.enabled=true`，无 matchIfMissing ⇒ 默认关 |
| `z-boot-cache-starter` | z-cache-spring-boot-starter | `${z-cache.version}` = 1.3.6 | `z.cache.enabled=true`，默认关 |
| `z-boot-mq-starter` | z-mq-spring-boot-starter | `${z-mq.version}` = 1.3.1 | **`zmq.enabled`**（前缀无点），`matchIfMissing=true` ⇒ 默认开 |
| `z-boot-gw-starter` | z-gw-spring-boot-starter | `${z-gw.version}` = 1.0.5 | **`zgw.enabled`**，默认开 |
| `z-boot-kb-starter` | z-kb-spring-boot-starter | `${z-kb.version}` = 1.0.5 | **`zkb.enabled`**，默认开 |
| `z-boot-vector-starter` | z-vector-spring-boot-starter | `${z-vector.version}` = 1.0.5 | **`zvector.server.auto-start`**，没有 `z.vector.enabled` 这个键 |
| `z-boot-graph-starter` | z-graph-spring-boot-starter | `${z-graph.version}` = 1.0.8 | `z.graph.enabled=true`，默认关 |
| `z-boot-rpc-starter` | z-rpc-spring-boot-starter | `${z-rpc.version}` = 1.0.4 | `z.rpc.enabled`，`matchIfMissing=true` ⇒ 默认开 |
| `z-boot-oss-starter` | z-oss-common | `${z-oss.version}` = 1.0.4 | 按 **`oss.provider`** 分支（`local` 为 matchIfMissing），没有 enabled 开关 |
| `z-boot-schedule-starter` | z-schedule-spring-boot-starter | `${z-schedule.version}` = 1.0.6 | 按 **`z.base.db.schedule.disabled=false`** 反向开关，没有 `z.schedule.enabled` |
| `z-boot-msg-starter` | z-msg-web | `${z-msg.version}` = 1.2.2 | **`z-msg.enabled`**（连字符不是点），默认开 |
| `z-boot-ctc-starter` | z-ctc-sso | `${z-ctc.version}` = 1.0.2 | **`z.boot.ctc.enabled=true`**（开关在 z-boot 这层，不在 L3；`ZBootCtcAutoConfiguration:27`），默认关 |
| `z-boot-llm-starter` | z-llm-starter | `${z-llm.version}` = 0.1.7 | `z.llm.enabled=true`，默认关 |
| `z-boot-mcp-starter` | z-mcp-starter | `${z-mcp.version}` = 0.2.1 | `z.mcp.enabled=true`，`matchIfMissing=false` ⇒ 默认关 |
| `z-boot-skill-starter` | z-skill-starter | `${z-skill.version}` = 0.2.2 | `z.skill.enabled=true`，默认关 |
| `z-boot-agent-starter` | z-agent-starter | `${z-agent.version}` = 0.1.4 | `z.agent.enabled=true`，默认关 |
| `z-boot-bot-starter` | z-bot-core | `${z-bot.version}` = 0.2.0 | 无开关（L3 全仓 `@ConditionalOnProperty` 0 命中） |
| `z-boot-agent-proxy-starter` | z-agent-proxy | `${z-agent-proxy.version}` = 0.1.1 | 无开关（同上） |
| `z-boot-script-starter` | z-script-web | `${z-script.version}` = 1.0.1 | 无开关（z-boot 侧 0 个 `@ConditionalOnProperty`；实体装配在 z-script-web 自己的 `spring.factories` → `ZScriptWebAutoConfiguration`）。1.0.15 才进反应堆，宿主前置：MySQL 建过 z-script 的 `_doc/002_deploy/init.sql`、数据源键写 `z.base.db.script.*`（写 `spring.datasource.*` 会静默回落 localhost/root） |

> **这一列的版本号已经在对外发布件里了，不只是仓内 property**：2026-09-26 逐个 curl repo1 上
> `z-boot-*-starter-1.0.16.pom`（flatten 已把 property 展开成字面量），**19/19** 抽出的
> `io.github.yuku123` 直接依赖与本表"聚合的 L3 坐标 + 版本"两列逐格一致、0 格不一致
> （量具：`~/.cache/zboot-1016/table-vs-published-1016.py` —— 期望值不手敲，整张表从本 README
> 机械解析，实测分母 19）。上一版这条对不上的是 `z-msg`
> （property 抬了但 1.0.14 发布件里还是 1.0.0）和 `z-llm`——两处都在 1.0.15 兑现了。
>
> ✅ 曾有一条**故意留着**的分叉已在 1.0.16 收掉，过程记在这里：2026-09-26 21:11 把根 pom 的
> `<z-msg.version>` 抬到 1.2.0 之后、1.0.15 发布之前，实测是 **18/19 一致 + 1 格已知分叉** ——
> repo1 的 `z-boot-msg-starter-1.0.15.pom` 当时仍写 `z-msg-web:1.1.0`（21:12 curl，`1.0.16` 404，
> `maven-metadata.xml` 的 `<version>` 列表停在 1.0.15）。仓内这一侧当时量过：`mvn -o -pl z-boot-integration-starters/z-boot-msg-starter -am package`
> 生成的 `.flattened-pom.xml` 里是字面量
> `1.2.0`。分叉确实只能靠发版收，改表格文字收不掉它——发完 1.0.16 后同一处回读：
> `z-boot-msg-starter-1.0.16.pom` = **`z-msg-web:1.2.0`**（21:58 curl，且它已不含 XML 注释、
> 多了一个 `<properties>` 块，见下面「BOM」一节），上面那条 19/19 就是对 1.0.16 重跑的结果。
>
> ⚠ **反向的账：19 个 pin 里有 5 个仍落后于 Central 的 `<latest>`**（同一张表、同一把尺，
> 但分母换成 repo1 的 **1.0.16 发布件**字面量后逐个读 `<artifact>/maven-metadata.xml`：
> **14 个 SAME / 5 个 LAG / 0 个读不到**，量具 `~/.cache/zboot-1016/latest-vs-published-1016.py`）：
> z-config 1.0.7→**1.0.8**、z-cache 1.3.1→**1.3.5**、z-mq 1.2.0→**1.2.1**、
> z-gw 1.0.1→**1.0.3**、z-vector 1.0.1→**1.0.3**。
> （1.0.15 那阵子这条尺量到的是 13 SAME / 6 LAG，第 6 格 `z-msg` 1.1.0→1.2.0 已随 1.0.16 发布兑现，
> 所以清单从 6 格缩到 5 格——这 5 格 1.0.16 **没有**顺带抬，抬号要按各仓回归单独判。）
> "落后"不等于"该抬"——每个 L3 的新版是否可用要按各仓的回归判，别照 `<latest>` 盲抬；
> 但这张表从此有了一个能自动跑的对账尺，抬号前拿它量一遍就行。

### BOM (2 个)

| 模块 | 说明 |
|---|---|
| `z-boot-dependencies` | **第三方**版本权威（spring-boot-dependencies 2.7.18 + jackson-databind 2.18.6 + druid 1.2.23 + log4j-core 2.25.4 + netty-bom 4.1.138.Final）。现发行（1.0.20）实测 `<dependencyManagement>` **155 条**（字面 108 / property 42 / BOM import 5；剥注释按 Maven 口径数条目，仓内与 repo1 那份 1.0.20 发布件同读数）、pom 1182 行（发布件扁平化后 1006 行）。1.0.19 发布件是 156 条（字面 109 / property 42 / import 5），少的那一条是 1.0.20 撤掉的 `io.prometheus:simpleclient` 直接条目。1.0.18 及以前它还夹带 3 条 `z-graph-*` 兄弟仓 pin，1.0.19 起全部搬进 fleet，这里只剩第三方 |
| `z-boot-fleet` | **兄弟仓（L3 `z-*`）**版本权威，1.0.19 新增。25 个版本格 property + **193 条**受管坐标（全部 `${z-*.version}` 形式，字面 0）、pom 行数随坐标增长（2026-10-06 实测：1.0.2 = 979 行 / 175 条，1.0.3 = 193 条，含 z-camuda 改名后的新坐标）。**不手写**：由 `_doc/003_script/gen_fleet_bom.py` 从磁盘上的兄弟仓 pom + repo1 实测存在性重算，抬号 = 重跑脚本。允许滞后于兄弟仓 HEAD，但每一格都有出处。175 而不是更多，是因为脚本的 `SKIP_ARTIFACTS` 里点名了 8 件**永不发布**的模块（`z-gw-examples` / `z-rpc-examples` / `bootstrap-gennerate` / `z-msg-example` / `z-ctc-admin` / `z-indexer-server` / `z-script-admin` / `z-camuda-admin`）——后 5 格是 2026-09-28/29 现读的：兄弟仓根 pom 用 `excludeArtifacts` 把它们挡在 bundle 外，但 `sibling_artifacts()` 是扫目录的、不看 `excludeArtifacts`，不登记就会永久挂一个 MISSING/PENDING 把 `--write` 的守卫变成噪音 |
| `z-boot-parent` | **消费入口**，1.0.19 新增，形状照 c2f-boot 的 `c2f-boot-parent`。`<parent>` = `z-boot-dependencies`（白拿地板）+ 自己 import `z-boot-fleet`（白拿兄弟仓）+ **22** 条 `z-boot-*` 自家 starter/base（版本键 `${z-boot.version}`，与本 pom 同一次发行）——自家 DM 合计 **23** 条（1 条 fleet import + 22 条自家件），再加 Java 8 的 `<pluginManagement>`（6 个插件）。用法见上面「方式零」：使用方一行 `<parent>`、依赖零 `<version>`。⚠ 这里的 flatten 必须是 `resolveCiFriendliesOnly`，不能沿用根 pom 的 `oss` —— `oss` 会剥掉整个 `<build>`，发出去的 parent 就只剩版本没有构建口径，而本机永远看不出来 |

> **2026-10-07 起两块 BOM 的发布件自给自足**：flatten 从 `resolveCiFriendliesOnly` 换成
> `oss` + `<pomElements>` 里 `properties` 与 `dependencyManagement` 双双 `keep`。换的原因不是内部口径，
> 是对外形状——旧发布件（`z-boot-dependencies-1.0.20.pom` / `z-boot-fleet-1.0.4.pom`）里
> **没有顶层 `<groupId>`**（INHERIT 自父）、也没有 `<scm>`，所以任何工程 import 地板或兄弟仓账，
> Maven 都得再去 repo1 拉一份 `io.github.yuku123:z-boot:1.0.19` 才解析得出坐标：我们的内部根 pom
> 因此在对外链上承重，它一漏发/一改名的后果就是地板 404。换完之后件里带 groupId、带 scm、`<parent>` 消失。
> 零漂移是实测的，不是推的：受管坐标 (groupId,artifactId,version,scope,type) 元组集与线上旧件
> **差 0**（floor 155/155、fleet 193/193）、共有键的 `(version,scope,type)` 面值**差 0**、
> `<properties>` 键数不变（105 / 27）、件内 `${...}` 引用全部由本文件自己可解、CI-friendly 占位符残留 0。
> 裸 `oss`（不加 `dependencyManagement keep`）会把 DM 整个打掉（155→0 / 193→0），那才是旧注释里
> "BOM 必须用 resolveCiFriendliesOnly" 的由来——那半句对，结论错。`z-boot-parent` **不跟着换**，
> 理由见上一行。这一改只是源码，落到 Central 要等下一次发 `z-boot-dependencies` / `z-boot-fleet`。

> 两个 BOM 的坐标空间**不相交**（floor 只管第三方，fleet 只管 `io.github.yuku123:z-*`），所以消费者把它们
> 并列 import 不会有 dm 优先级打架。**代价**：每个 `z-boot-*-starter` 要显式 import 两次（见下面「项目结构」）。
> 为什么要拆：1.0.18 之前兄弟仓版本格住在**根 pom 的 `<properties>`**、经
> `z-boot-integration-starters/pom.xml` 的 36 条 `<dependencyManagement>` 下发，于是"抬一格兄弟仓版本"
> = 重发整个 z-boot（根 + floor BOM + 23 个 starter），而 floor 里那些第三方一个字都没变。
> 拆完之后：抬兄弟版只重发 `z-boot-fleet` 一个文件夹就能让**直接 import fleet 的消费者**吃到；
> 走 `z-boot-*-starter` 的消费者还要连 starter 一起重发（starter 的 pom 把 `import z-boot-fleet:<字面>`
> 写死了，见上面「版本从哪来」那段链条）。
>
> ✅ **"允许滞后"的代价已经结清，最后一格是 z-ctc**：1.0.19 那阵子 fleet 只能钉 **1.0.1**，因为仓里
> `<revision>` 已写到 1.0.2、而 1.0.2 在 repo1 实测 404（`z-ctc-1.0.2.pom` 与 `z-ctc-core-1.0.2.pom` 都是；
> 同一坐标 1.0.1 探活 206）⇒ 那一版压根没落进 Central，fleet 按"只钉实测存在"的规矩不能收。
> 现在 z-ctc 1.0.2 补齐了（`z-ctc` / `z-ctc-core` / `z-ctc-sso` 三件 `.pom` 实测 206），
> fleet 1.0.1 的 `<z-ctc.version>` 已经跟着抬到 **1.0.2**。z-graph 1.0.7 / z-kb 1.0.3 那两格 1.0.19
> 也已兑现（Java 8 移植版真上了 repo1，实测 200 后 `--write` 重算收进来的），现值分别是
> **1.0.8** / **1.0.5**；此前 class-file 61 的 1.0.5/1.0.2 会在 Java 8 运行时
> `UnsupportedClassVersionError`，靠消费者自己覆盖 dm 顶掉的那段临时账已经可以撤了。

### 消费模型：各仓统一继承 `z-boot-parent`（1.0.19 起）

z-opc-foundation 下每个仓的根 pom 从此只写一次 `<parent>`，不再自己维护版本属性表。
**下面这套步骤是 2026-09-28 拿 z-cache 当试点量出来的**，四个坑全是当场踩到、当场改掉的，
不是推演——所以照抄之前先把两把尺跑起来：`python3 _doc/003_script/parent_preflight.py --repo <仓>`
（迁前：哪些键可删/必须留/悬空，以及**每个 `${key}` 挂在哪些坐标上**，见它的第 5 节）和
`python3 _doc/003_script/central_pom_scan.py`（迁后：发布态 pom 的合法性）。

1. **先留底**：`mvn -B -DskipTests clean package dependency:tree`，把 tree 里的
   `groupId:artifactId:jar:version` 去重排序存成基线。这一步不能省：迁移的判据不是"能构建"，
   而是"**除了我明确要改的，一件版本都没漂**"。
2. `<parent>` 换成 `io.github.yuku123:z-boot-parent:1.2.4` + **`<relativePath/>` 留空**
   （parent 不在磁盘上，在 repo1）。原来是 `com.zifang:z-opc:1.0.0-SNAPSHOT` 这类
   **只在作者 `~/.m2` 里存在**的本地 parent 的仓，这一步顺带把"换台机器连 pom 都读不动"修掉
   —— z-cache 那句 `<relativePath>../pom.xml</relativePath>` 指向的是一个**不存在的路径**。
3. 删掉自家 `<properties>` 里 parent 已供给的版本键（`z-util.version`/`util.version`/
   `z-boot.version`/`maven.compiler.*`/编码…），并把子模块里引用这些键的 `<version>` 整条删掉，
   改由 DM 下发。**与地板面值不同的那一格必须留着**（z-cache 的 `log4j2.version=2.17.2`
   对地板 2.25.4 是刻意的零漂移选择，删掉就是悄悄换实现）。
   判"供不供"要按**坐标**判，不是按键名：z-vector 的 `zutil.version` 键名父链没有，但 fleet
   按坐标管着 `z-util-core/math/ml` 且面值同为 1.0.13 ⇒ 该删；而 `protobuf-java-util` 地板
   真的不管（只字面管 `protobuf-java`）⇒ 删键当场悬空。preflight 的第 5 节逐处给出这个结论。
4. 在仓根 `<dependencyManagement>` 里给**自家每个模块**补一条 `${project.version}`。
   这条不是装饰：继承来的 DM 会改写**传递依赖**的版本，而 fleet 里本仓那一格钉的是 repo1 的
   **旧发布件** ⇒ 不补这格，`z-cache-server` 的 shade fat jar 会把 `z-cache-common` 的
   **1.3.5 字节码**打进 1.3.6 的包里（迁移前被 z-opc 的 DM 压成 1.3.4，一样是错的）。
   补上后 tree 与 shaded jar 都回到 1.3.6（实测 `Including …:1.3.6 in the shaded jar`）。
5. ⚠ **dm 优先级反直觉的一处**：`<scope>import</scope>` 进来的 BOM **顶不过**从 parent
   继承来的**直接** DM 条目。z-cache 保留了 `log4j-bom:2.17.2` 的 import，实测 4 件
   log4j 仍然漂到地板的 2.25.4 ⇒ 要压回去必须按坐标逐条写**直接**条目（`log4j-api` /
   `log4j-core` / `log4j-jul` / `log4j-slf4j-impl`）。同理 `snakeyaml`：monorepo 那侧钉 2.0
   （CVE-2022-1471），地板跟 spring-boot 2.7.18 给 1.30，不显式写就静默降版本。
6. ⚠ **悬空属性**：z-cache 的 javadoc 插件写着 `${compile.version}`，全仓 11 个 pom 引用这个键、
   只有它没定义、父链里也没有 ⇒ 传进插件的是字面量 `"${compile.version}"`，而 `failOnError=false`
   把它吞了，所以这处点伤一直没现形。迁移会换掉父链，**这类借自旧 parent 的属性一定当场炸**，
   正好是一次清账：`grep -oE '\$\{[a-zA-Z0-9_.-]+\}'` 逐仓对一遍定义。
7. ⚠ **发布形状：换了 `<parent>` 就必须自己把 pom flatten 掉**，否则发出去的是"带着 org parent 的 raw pom"。
   `z-boot-parent` 那条 flatten 声明是 `<inherited>false</inherited>`（`z-boot-parent/pom.xml:257-264`，
   它自己用 `resolveCiFriendliesOnly`），**不会**把 flatten 下发给消费仓——它当初的理由是"这 30 个仓发的
   是非扁平 pom，凭空继承一条插件声明只有惊讶"，而迁移恰恰把它证伪了：加了 `<parent>` 之后
   "非扁平"就等于把发布件的依赖含义挂在那条 parent 链上。判据按**本仓现在中央上是什么形状**来定：
   - 本来发的是自包含 raw pom（`z-graph:1.0.7`、`z-rpc:1.0.3` 这种，`<parent>` 计数 0）⇒ 本仓
     `<build><plugins>` 里**常开**补 flatten `oss` + `updatePomFile`（形状照 `z-cache/pom.xml:160-193`，
     版本钉 1.5.0：门禁机 Maven 3.6.0 实测只有 1.5.0 rc=0）。**别挂 `central` profile**——不带
     `-P central` 的 `mvn install` 会把带 parent 的废 pom 装进仓里。
   - 本来就发带 `<parent>` 的扁平 pom（`z-skill` 的叶子模块 0.2.0 就带 `<parent>z-skill:0.2.0</parent>`）
     ⇒ **保持它自己的 flattenMode 不动**，链子多一级是它既有的口径，不是这次迁移引入的。
     但要清楚：`resolveCiFriendliesOnly` 只展开 `revision/sha1/changelist`，**不会**把
     `${netty.version}` 这类解析成字面量，所以这些仓的发布含义确实随 parent 链走。
   - 回读判据：每份 `.flattened-pom.xml` 的 `<parent>` 计数、`com.zifang` 计数、悬空 `${...}` 都要和
     **本仓中央上那一版**逐字对得上，而不是全组织统一成 0。
8. ⚠ **地板把 logback 从所有树里摘了**：`z-boot-dependencies/pom.xml` 里 `spring-boot-starter-logging`
   那一条（现读 499-509 行；行号随抬号会漂，按坐标名找）写了 `*:*` 通配 exclusion（逐字抄自 c2f 的
   `c2f-boot-third-dependencies/pom.xml:345-355`，它那一侧还配套把 log4j2 整族喂到 2.25.4）
   ⇒ 继承 parent 之后 `logback-classic`/`logback-core`/`log4j-to-slf4j`/`jul-to-slf4j` 从每棵树里消失。
   **这格按"作用域"判，不按"少了几个坐标"判**：
   - 先看这个模块自己有没有 exclusion。`z-config-admin`/`z-rpc-admin`/`order-service`/`user-service`
     从建仓那个提交就自己排掉了 starter-logging（`git log -S` 命中的是 init 提交）⇒ 它们本来就不吃
     logback，通配 exclusion 对它们是惰性的，生产日志实现（log4j2）没动。
   - 真正掉的是 **test 作用域**那一串（`z-graph` 87→83、`z-skill` 73→68 少的都是它）：后果只是测试台
     多打两行 `SLF4J: Failed to load class "org.slf4j.impl.StaticLoggerBinder"`。这两仓现读
     `find -name "logback*.xml"` = 0 个、代码里 0 处 logback/log4j 引用 ⇒ **不补**，
     别看见树里少了 logback 就每仓加一条依赖。
   - 确实要 binding 的仓按既有写法自己声明，别改地板：运行期用 slf4j-simple（`z-graph-bolt-server`、
     `z-vector`），测试期用 test 作用域的 logback-classic（`z-rpc-spring-boot-starter/pom.xml:74-89`）；
     版本都不用写——地板 import 的 `spring-boot-dependencies` 供着。
9. ⚠ **"中央上有这件"不等于"这件读得动"**：ranged GET 拿 206 只证明文件在，不证明它的 pom 解析得了。
   `io.github.yuku123:z-vector:1.0.1` 那个根 pom 写着 `<parent>com.zifang:z-opc:1.0.0-SNAPSHOT</parent>`
   （`relativePath ../pom.xml`），而这件只在作者机器的 `~/.m2` 里存在、repo1 永远没有 ⇒ 任何干净机器
   解析 `z-vector-api:1.0.1` 必挂。Central 不可覆盖 ⇒ **这种发布号是永久残次品，只能换号**
   （z-vector 第一个自包含的是 1.0.3/1.0.4，根 pom `<parent>` 计数 0）。这条只有 repo1-only 那遍
   复跑能抓到，本机 `~/.m2` 里恰好有那件快照就一路绿。所以每仓还有一遍必查：
   把自己依赖的每个内部件 `curl` 回来读 pom，`<parent>` 指向 `com.zifang` 的一律抬号。
   **同一个坑的第二种死法**：`<project><version>` 写 `${revision}` 而仓里没有常开 flatten ⇒
   发上去的 pom 上那行就是字面的 `${revision}`，使用方一样解析不出（`${project.version}` 反而没事，
   它能被消费方自己的模型补出来，见上面步骤 3 的实测）。现算工具 `central_chain_probe.py` 把这类判成
   `UNRESOLVED_OWN_VERSION`：fleet 那 175 格里曾经有 1 格 = `z-agent-proxy:0.1.0`（repo1 那份 pom 的
   `<version>` 就是字面 `${revision}`）。✅ 这一格已按这条修法兑现：fleet 现钉 **0.1.1**，repo1 的
   `z-agent-proxy-0.1.1.pom` 里 `<parent>` 计数 0、`<version>` 全是字面值。
10. ⚠ **删掉 `spring-boot-dependencies` 的 BOM import，会连带删掉它那 14 条受管项自带的 `<exclusions>`**。
    Boot 的 DM 不只供版本：`spring-boot-dependencies:2.7.18` 里有 14 条带着 exclusion
    （`httpclient`/`commons-dbcp2`/`elasticsearch-rest-client(-sniffer)`/`activemq-*`/`artemis-*`/`htmlunit`/`solr-solrj`
    排 `commons-logging`，`quartz` 排 `c3p0`+`com.zaxxer:*`，`micrometer-registry-stackdriver` 排 `javax.annotation-api`，
    **`com.mysql:mysql-connector-j` 排 `com.google.protobuf:protobuf-java`**）。地板的对应条目只写版本，
    而"按坐标写直接条目"是**整条替换** ⇒ 迁移后 `protobuf-java:3.25.5` 会从 mysql 底下冒进树，基线里它压根不在
    （实测 z-qa / z-schedule 各 +2 行、z-mist 第一遍 +5 行并被打进 shade 包，第二遍照抄 Boot 那条 exclusion 后回到 0）。
    判据：tree diff 里出现**只增不减**的新坐标时，先回 Boot 的 DM 查一眼有没有对应 exclusion，别当传递漂处理。
    各仓的过渡写法见 `z-mist/pom.xml:181-199`（另有 z-qa / z-kb / z-schedule 同一处）；
    根治在地板——`z-boot-dependencies` 的 mysql 条目该补上同一条 exclusion（**1.0.20 待办**）。
    commons-logging 那一族实测**无差**（z-oss 2↔2、z-qa 2↔2、z-indexer 3↔3），所以今天只有 mysql 这条会咬人；
    但换 Boot 版本或者改地板 DM 时，这 14 条要重新数一遍。

11. ⚠ **父链的 pluginManagement 把 surefire 压成 2.22.2，而 2.22.2 不替 JUnit 5 补引擎 ⇒ 测试面静默归零**。
    z-ctc 实测：基线没钉 surefire（浮动到 3.5.4，3.x 自己会补 engine）跑 `12 tests`；接上 parent 后
    **同样的依赖声明**跑 **0 个**，`BUILD SUCCESS` 照样绿。根因是本仓只有 `junit-jupiter-api`、
    没有 `junit-jupiter-engine`。修法=显式加 engine（test 作用域、不写版本，地板 import 的 junit-bom 5.9.3 下发），
    加完复测 12/12。**判据：逐模块比较基线与迁移后的测试数**（`--- surefire:x.y.z:test (default-test) @ 模块 ---`
    后面的 `Results:` 那一段，别把"每类一行"和"模块小计"加在一起数），掉到 0 就是这条。
    反例也有：z-task/z-ext/z-meta 两边每模块相等（前者根 pom 已声明 engine，后两者本来就 0 测），z-webide 151↔151、z-lc 4798↔4798。

12. ⚠ **内部仓（`<parent>` 是 `com.zifang:z-opc` / `com.zifang:z-tool` 那一族幻影）摘掉幻影 parent，
    会静默降档幻影里那些"直接 DM 条目"**。z-ext / z-task / z-meta 三仓在一小时内各自独立撞上同一格：
    `org.yaml:snakeyaml` 从 **2.0 掉到 1.30**（那 2.0 只存在于幻影父 pom 的直接条目里，是 CVE-2022-1471 的修法；
    地板根本不供 snakeyaml，Boot 2.7.18 的 BOM 供 1.30）。z-meta 另撞 `com.mysql:mysql-connector-j` 8.0.33
    和它的 `protobuf-java` exclusion（就是步骤 10 那条）。**别等 tree diff 告诉你**：先把
    `~/.m2/repository/com/zifang/z-opc/1.0.0-SNAPSHOT/z-opc-1.0.0-SNAPSHOT.pom`（58KB，**178 条直接 DM**、
    1 条 floor:1.0.18 import、直接条目上 0 exclusions）里每一格坐标+版本 dump 出来，与新链实解析值逐格比，
    凡"新链不供"或"新链更低"的都按坐标写直接条目 + 一行实测理由（z-lc 的写法见它根 pom DM 里那段逐格判词：
    供不到本仓树的格**明确写"不写"**，比默默补齐更好读）。

13. ⚠ **本仓不写 `name/description/url/developers/scm`，flatten `oss` 会把父链的元数据印进每一份发出去的 pom**，
    而 Central 会因缺 `<name>` 把**整批**判 FAILED（实测 deployment `cafb3434`：`z-ctc-admin@1.0.2` 三条 errors =
    `Project name is missing` + `Dependency management dependency version information is missing for
    mybatis-plus-core/extension`）。症状是"读回来的 `<description>` 是 z-boot 那句、`<url>` 变成
    `…/z-boot/z-boot-dependencies/z-boot-parent/z-ext/z-ext-core` 这种拼出来的路径"（z-ext 与 z-meta 都现测到）。
    ⇒ 首发/抬号前先确认仓里自有元数据齐，且 DM 里每一条都带版本。

14. ⚠ **发中央必须在 `central` profile 的插件配置里写 `<autoPublish>true</autoPublish>`**。
    插件默认 `autoPublish=false`：那时 `mvn deploy` 一样是 rc=0、一样打 `Uploaded bundle successfully`、
    一样 `BUILD SUCCESS`，但 deployment 只会停在 `VALIDATED`、`errors=[]`，构件**永远不公开**。
    实测 2026-09-29 那批：25 仓里 4 仓（z-agent `731e7f60` / z-agent-proxy `3af5b104` / z-bot `9ea83397` /
    z-mcp `6baf402c`）没写这行，上传后 40+ 分钟仍停在 VALIDATED，而写了的 21 仓都在十几分钟内 PUBLISHED。
    日志里的措辞当场就能分辨：`Deployment will publish automatically` ↔ `Deployment will require manual publishing`
    （后者要去 central.sonatype.com 的门户点 Publish，插件没有触发发布的 API）。
    ⇒ **判"发没发成功"永远不能只看 deploy 的 rc**，要么点 `/deployments` 的 `deploymentState`
    （`central_deployment_status.py`），要么点 `repo1_census.py` 的可见性。
    ⇒ 已经停在 VALIDATED 而 repo1 上**整号缺席**的那批，正确处置是**同号重发**（中央只禁覆盖已进索引的版本，
    没公开的槽不是烧号）：实测四仓重发后新 deployment `54e4d511`/`5f941884`/`dc779a6f`/`bac502cf`
    措辞全变 `Deployment will publish automatically`，几分钟内进 `PUBLISHING`。

15. ⚠ **发中央的 mvn 命令必须带 `-Dgpg.passphrase="$CENTRAL_GPG_PASSPHRASE"`**。
    z-boot 自己的发布件把 `--pinentry-mode loopback` 写死在 pom 的 `gpgArguments` 里（`pom.xml:139-158`），
    但兄弟仓的 `central` profile 只声明插件、没有那三行 ⇒ maven-gpg-plugin 只有在**拿到** `gpg.passphrase`
    时才自己补 loopback，两者都缺就退化成 `gpg: signing failed: No pinentry`。实测 2026-09-29 一次四仓
    全在 3~4 秒 rc=1，而 flatten/source/javadoc 都已跑完，看起来像"上传坏了"，其实是签名第一步就死。
    命令口径（走串行闸门，别绕）：
    `bash _doc/003_script/mvn_gate.sh -B -f <repo>/pom.xml deploy -Pcentral -DskipTests -Dgpg.passphrase="$CENTRAL_GPG_PASSPHRASE"`

16. ⚠ **地板不再钉 `io.prometheus:simpleclient`，聚合件不再替消费者带 log4j2→slf4j2 绑定**
    （2026-09-29，CEO 裁定「两件都进地板 1.0.20」；落点 = floor 1.0.20 + parent 1.0.21）。
    两条都是"编译期隐身、启动期现形"，入口是一个只继承 parent 的最小外部工程（净室量出来的）：
    - floor 1.0.19 里那条按坐标写的直接条目 `simpleclient=0.8.1` **顶穿**了 `simpleclient_common:0.15.0`
      自己父 pom（`simpleclient_bom`）供的 0.15.0 ⇒ 树变成
      `micrometer-registry-prometheus:1.9.17 → simpleclient_common:0.15.0 → simpleclient:0.8.1`，而
      `PrometheusMeterRegistry` 引用的 `io.prometheus.client.exemplars.ExemplarSampler` 从 0.15.0 起才有
      ⇒ 启动报 `NoClassDefFoundError`。删掉那格（连同 `<simpleclient.version>` 那条没人引用的属性）后
      同一棵树落 **0.15.0** + 三个 `simpleclient_tracer_*`，不需要地板再钉。
    - `z-util-core` / `z-gw-core` 的**发布 pom** 把 `log4j-slf4j2-impl` 写成 compile 直接依赖，顺着聚合件摊给
      消费者；用默认 logback 的 Boot 应用在 `SpringApplication` 初始化就抛
      `log4j-slf4j2-impl cannot be present with log4j-to-slf4j`。现测 20 个聚合件里**恰好 8 个**有这条路径
      （config / gw / kb / msg / rpc / schedule / script / vector，逐路径见 `--repo` 版量具），只给这 8 个的
      兄弟件直属依赖加 `<exclusions>` —— 不在地板上下通配，那会重演步骤 5 那次 logback 全场消失。
      要 log4j2 后端请引 `z-boot-web-starter`（它经 `spring-boot-starter-log4j2` 正规地带绑定）。
    净室前后逐坐标 diff 就这些（129 格 → 131 格）：移除 `simpleclient:0.8.1` 与
    `log4j-slf4j2-impl:2.25.4`；新增的是 `simpleclient` 落 **0.15.0**（同坐标换号，不是多出来）
    加三格 `simpleclient_tracer_{common,otel,otel_agent}:0.15.0`；其余只是自家 4 格 `1.0.20→1.0.21`。
    ⚠ 比这两遍时**只认树行**（`g:a:jar:v:scope` 五段），别对整个 log 提四段：`mvn` 那句
    `Artifact commons-logging:commons-logging:jar:1.2 is present in the local repository…` 是下载噪声，
    按四段提会平白多出一格"新增依赖"，看着像这次改动带来的副作用（这次就先把它写进了账）。
    ⇒ **修在链上 ⇒ 消费者必须把 `<parent>` 抬到 1.0.21 才吃得到**；本组织那批过渡性的
    `simpleclient(-common)=0.16.0` 直接 DM 实测只有**三个仓、每仓两格**（z-gw / z-indexer / z-opc，
    共 6 格；z-lc 只在注释里出现过"幻影 0.16.0"，仓里没有实格），2026-09-29 消费者轮随
    `<parent>` 一起撤掉，解释这两格的注释同步改口成"当时为何写、现在为何撤"。
    发完在**空本地仓 + repo1-only** 那遍复测过（`-Dmaven.repo.local` 全新目录，日志里
    `Downloading from repo1:` 257 行才算净室）：131 格里 `simpleclient` 落 **0.15.0**（含
    `simpleclient_common` 与三格 tracer），`log4j-slf4j2-impl` **0 命中**，而正规绑定
    `log4j-slf4j-impl:2.25.4` 经 `spring-boot-starter-log4j2:2.7.18` 照样到场 ⇒ 不是"把日志搞没了"。
    Central 侧另外三处对账：`repo1_census` 29 坐标 / 98 件 / 缺件 0；`central_chain_probe` 175/175 读得通；
    逐件比 1.0.20→1.0.21 的对外 `<dependency>` 格，8 个目标聚合件各多一条排除、
    `z-boot-cache-starter` 那一类非目标件**一行不差**（正向对照），floor 两份发布 pom 只差那格 + 自身号。

17. ✅ **消费者轮落地：33 仓 `<parent>` 齐到 1.0.21，过渡钉全撤，逐仓真构建收口**（2026-09-29）。
    三把刀在 [`_doc/003_script/`](_doc/003_script/) 里留档：`tierA_parent21.py`（抬 `<parent>` + 撤钉，写死每文件期望命中数，
    全量算完才全量写）、`tierA_comments.py`（把解释被撤钉子的注释改口成"当时为何写、现在为何撤"，
    ⚠ 这一把**故意匹配注释正文**，所以绝不能像上一把那样先把注释抹成空格）、`tierA_matrix.sh`（逐仓
    `clean package -DskipTests` 串行矩阵，同一把 `mvn_gate.sh` 锁）。量到的现状：
    - 覆盖面：**33 个仓**（口径 = 仓根 pom 剥掉注释后 `<parent>` 块指 `io.github.yuku123:z-boot-parent`；
      注释里的假 `<parent>` 会被普通正则提走，必须先剥注释再提 —— 这一版脚本就为此返过一次工），
      面值 33/33 都是 **1.0.21**，且 HEAD 与工作区同号（逐仓 `git show HEAD:pom.xml` 与盘上比过）。
    - 撤钉实测：`simpleclient(-common)=0.16.0` 那批过渡条目**全组织 0 命中**（口径 = 逐 pom 剥注释后提
      结构，不是 grep 整文件）；`z-report` 删掉 `<z-boot.version>1.0.17</z-boot.version>` 与它压的
      `z-boot-web-starter` / `z-boot-datasource-starter` 两条直接 DM；`z-camuda-admin` 的
      `<z-boot-fleet.version>` 1.0.0 → 1.0.1。留下的 52 格字面 `z-boot-*` 面值**全部在 z-boot 自己的
      BOM 管道里**（`z-boot-dependencies:1.0.20` × 23、`z-boot-fleet:1.0.1` × 23、兄弟聚合件 `1.0.21` × 6），
      消费者仓**一格字面 z-boot 面值都没有** —— 这就是"消费入口只有一个"的可验形状。
    - ⚠ **撤钉判据有一条硬前置：模块的 parent 链走不走得到 z-boot-parent**。矩阵里唯一那只 FAIL 就是它：
      `z-schedule/z-schedule-admin` 的 `<parent>` 是 `spring-boot-starter-parent:2.7.12`（建仓就有的独立
      应用形状，`maven.deploy.skip=true`、永不上 Central）⇒ 它**整条 z-boot-parent 的直接 DM 都不继承**，
      删面值不是静默降号而是读 pom 阶段就退：`The project io.github.yuku123:z-schedule-admin:1.0.0 has 2
      errors: 'dependencies.dependency.version' for io.github.yuku123:z-boot-web-starter:jar is missing`
      （2 秒退出，编译都不开始）。⇒ 这一格只能**抬面值 1.0.17→1.0.21 并留着**，同形状还有一格
      `z-opc/z-product/**`（没有 `<parent>`、也不在 z-opc `<modules>` 里的独立根 pom，`z-boot.version`
      = `1.0.0-SNAPSHOT`）：矩阵永远测不到它，别把它当成漏删。
    - ⚠ **`publish_bump_check` 的 `SAME` 会假阴，`BUMP` 不会**：它比的是盘上 `.flattened-pom.xml`，
      而 flatten 是 build 阶段产物 ⇒ 抬号一刀之后不重新 `package` 就跑，读到的是**上一轮的旧对外形状**
      （实测 z-oss-core / z-qa-core 那份 flattened 里还是 `z-boot-web-starter:1.0.19`、mtime 差一整个下午，
      与中央同号那份逐字相同 ⇒ 报 SAME，可盘上的 `<parent>` 早已是 1.0.21）。判账必须在构建矩阵跑完
      之后再跑一遍。
    - 验证覆盖面（33 仓一个不漏，**级别按仓记清，别糊成"33 仓全净室"**）：`tierA_matrix.sh` 30 仓串行
      `clean package -DskipTests` ⇒ 29 PASS + 那只 FAIL（`z-schedule` 修完 warm 复跑 43.2s SUCCESS，
      4 模块全绿含 admin）；矩阵里故意排除的 3 仓各走别的一遍 —— `z-report` 走**净室**（空本地仓 +
      repo1-only：`Downloading from repo1` 761 行 / `from central` 0 行，15:01 min BUILD SUCCESS），
      `z-gw` 10s / `z-camuda` 13s 走 warm。⚠ 净室那一遍在 `z-schedule` 上**中途卡死被停掉**：日志 14 分钟
      零增长、`lsof` 里 6 条到 `127.0.0.1:7896` 的连接全在 `CLOSE_WAIT`（本机代理掉了，不是仓库损坏），
      所以那一仓只有 warm 级别。
    - ✅ **撤钉之后，中央已发布件里的旧面值会不会咬消费者 —— 对认 parent 的消费者：不会**。探针
      只继承 `z-boot-parent:1.2.4`、只引中央已发布的 `z-config-core:1.0.9`（那份发布 pom 里
      `z-boot-web-starter` / `z-boot-datasource-starter` 都**写死 1.0.19**），`dependency:tree` 实测
      两支都落 **1.0.21**、整棵树 `1.0.19` **0 命中**（父链直接 DM 管得住传递件的面值）。
      ⇒ 消费者"吃到地板那一刀"的条件**只有 `<parent>` 抬到 1.0.21 这一条**；已发布 pom 里那批 1.0.19
      面值是**账目/对外契约债**（只有不认 parent 的外部消费者会按 pom 字面拿到没有 log4j2 排除的旧聚合件），
      不是本组织身上的活雷 ⇒ 它**不该再作为"必须现在重发"的理由**，更不值得为它单独起一条
      为它单独起一条 fleet → parent → 自家件齐抬的梯子；攒进下一次真实发版批次一起做。
    - ⚠ **真还在咬人的是根上那一格，不是聚合件转发**：同一棵探针树里
      `z-util-core:1.0.14 → log4j-slf4j2-impl:2.26.1` 是**直接 compile 传递**，而
      `spring-boot-starter-log4j2:2.7.18` 同时供 `log4j-slf4j-impl:2.25.4`。步骤 16 那一刀只断了
      "聚合件替消费者转发"这一环，`z-util-{core,media,monitor,proxy,source}` 与 `z-gw-core` 自己的
      发布 pom 仍带绑定 ⇒ 用默认 logback 的外部应用只要引 `z-util-core` 就还是会在 `SpringApplication`
      初始化炸 `log4j-slf4j2-impl cannot be present with log4j-to-slf4j`。修它要动 z-util 的**发布形状**
      （改 provided / 把绑定拆成单独件），是功能级发版 ⇒ 与地板那几处待裁口径同批做，别在消费者轮里顺手改。
    - 抬号账（矩阵跑完后重测，不吃假阴）：`NEW=43 / SAME=168 / BUMP=37 / SHAPE=0 / REDUCED=1 / SKIP=4 /
      UNREAD=0`，**15 个仓**至少一件 BUMP（绝大多数是 `z-util 1.0.13→1.0.14`、`z-graph 1.0.7→1.0.8`、
      `z-vector 1.0.4→1.0.5` 这类兄弟仓随 fleet 抬的面值）；其中 **7 个仓、13 件**的对外 pom 里
      `z-boot-*` 还写死 1.0.19（z-config / z-indexer / z-mist / z-msg / z-oss / z-qa / z-script）——
      这 13 件就是"重发批次"的清单。⚠ 口径：这里数的是**件**，步骤 16 那句"8 仓 14 格"数的是**格子**，
      两次测法不同（一次扫中央 pom 的依赖条目、一次比 flattened 与中央的差集），别互相抄。
18. **消费者轮收尾（2026-09-29 夜）：撤三处死钉 / 悬空键，并把"发布 pom 的兄弟依赖边"变成量具**。
    三处都是现测出来的，不是猜的：
    - `z-opcs` 仓根 5 条 `z-cache-*` / `z-mq-*` 直接 DM 条目 + `z-opcs-server` 2 条 starter 字面
      `<version>1.0.2</version>` ⇒ **删掉，面值交继承来的 fleet（1.3.6 / 1.3.1）**。理由：repo1 现读的
      `io.github.yuku123:z-cache:1.0.2` 与 `:z-mq:1.0.2` 都写着
      `<parent>com.zifang:z-opc:1.0.0-SNAPSHOT</parent>`，中央从来没有那件 parent ⇒ 这台机器之外
      **整条 1.0.2 线连 pom 都读不动**（原先那两条注释写的"解法在 z-cache 侧重发新号"这一判已下：
      新号 1.3.6 / 1.3.1 早就在中央）。往下压到 1.0.2 是当时为了灭"半新半旧"选错了方向 ——
      往上交给 fleet 才对。兼容性量过：本仓只用 `ZmqTemplate` 一支，四参 `syncSend(topic,tag,key,body)`
      在 1.3.1 源码 `ZmqTemplate.java:83` 仍在，调用点 `EventPublisher.java:80` 走
      `ObjectProvider.getIfAvailable()`（拿不到就降级进程内总线），z-cache 的类零引用（锁走
      spring-data-redis 的 `StringRedisTemplate`）。
    - `z-schedule/z-schedule-admin` 的 `z-util.version` **1.0.13 → 1.0.14**：同一 reactor 其余模块由
      fleet 供 1.0.14，admin 留 1.0.13 就是仓内半新半旧，且它打的镜像吃旧字节码。键**必须留**
      （步骤 17 那条 `spring-boot-starter-parent` 前置条件坑），这里只抬面值。
    - `z-opc` 根的 `util.version=1.0.13` **死键删除**：那条注释说"全仓 13 个 pom 引用 ⇒ 删键当场悬空"，
      而消费者轮已把引用点逐个清掉了 —— 现测全仓 pom **剥掉 XML 注释**后 `${util.version}` 引用 0 处
      （⚠ 不剥注释会数出 5 处，全是注释里的字面文本；这就是步骤 17 那条"注释里有假 `<parent>` 块"
      的同一个坑在 z-util 键名上的复发）。
    - 验证：`mvn_gate.sh` 真跑 `clean package -DskipTests` ⇒ z-opcs 19.1s / z-schedule 25.4s，
      两仓各 4 模块全 SUCCESS、6 处 `Compiling`（不是增量跳过）；`dependency:tree` 实测
      z-opcs-server 全线 `z-cache-*:1.3.6` + `z-mq-*:1.3.1`、`1.0.2:` 0 命中，
      z-schedule-admin 落 `z-util-core:1.0.14`；z-opc `validate` 全模块通过、z-agent 树落 `z-util-*:1.0.14`。
      收尾后全仓再数一遍 z-util 键名：**只剩 `z-util.version` 一种**（fleet 与 z-schedule-admin 两处 DEF，
      同值 1.0.14），`util.version` / `zutil.version` 归零 ⇒ 待办里那条"8 仓三种键名"结清。
    - 新量具 `_doc/003_script/published_graph_audit.py`：查**发布 pom 里的兄弟依赖边**在中央取不取得动。
      这一层另两个量具都覆盖不到 —— `central_chain_probe` 走 `<parent>` 链、`repo1_census` 数坐标在不在，
      而"聚合件指向一个中央没有的 starter 版本"这种形状两边都不报，消费者却当场炸。
      三处口径必须先做对，否则全是假报警（第一版就踩了前两条）：① 版本 `${...}` 与本仓 DM 的
      **无版本依赖**要沿中央回读的父链补值（fleet/地板/自家根 pom 的 DM 都是合法供值处，
      现测 z-ctc-core:1.0.2 那 9 条无版本依赖全由 `z-ctc:1.0.2 → z-boot-parent:1.2.4` 供上 ⇒ 不是缺陷），
      链上也补不出才算 `NO_VERSION_UNMANAGED`；② `packaging=pom` 的聚合件**没有 jar 是正常形状**
      （`z-util-all` / `z-util-serialize` 各被误报过一次）；③ repo1 有秒级超时（同一 jar 先 `JAR_0`
      后 206）⇒ `code=0` 一律重试 3 次并单列，不判断链。
      实测结论（238 个自家坐标 / 628 条内部边，去重后逐条点）：**使用点 361 条 0 断**、登记位 267 条
      只有一格悬空 —— `z-ctc:1.0.2` 的 DM 登记了 `z-ctc-admin:1.0.2`，而 admin 是本仓
      `<excludeArtifacts>` 刻意永不上中央的（`z-ctc/pom.xml:96-100` 写明：这一格是为让
      "自家坐标一律 `${project.version}`"不再有例外而**故意留的登记位**）⇒ 别把这一格当缺陷去"修正"它，
      重发批次也不要删；消费者只有主动去引 admin 才会碰到，而那正是本仓决定永不提供的件。
      另有 **46 种"指向旧号"的边**（最大头：30 个发布件的 `z-util-core` 还写 1.0.13、
      11/12 个写死 `z-boot-web-starter` / `z-boot-datasource-starter:1.0.19`、
      `z-agent-kernel-*` 0.1.0/0.1.1 vs 现 0.2.1）⇒ 与步骤 17 那 13 件同一族，全是**账目债**，
      攒进下一次发版批次，别为它单独起梯子。
19. **fleet 版本面归零 + 跨仓幻影 `com.zifang` 钉分三类（2026-09-29 夜第二轮）**。
    - fleet 侧待办已被实测作废（原先记的是"21 格待抬"）：`z-boot-fleet` 现 **25** 个 `z-*.version` 格，
      逐格比各仓仓根 `revision` 或 `</parent>` 后第一个 `version` ⇒ **25/25 同值，落后 0 格**；
      这 25 格展开成的 **175 条依赖格逐件 ranged GET 全 206，404 零、超时零**；键名也只剩 `z-util.version`
      一种。父链自身在中央可读（`z-boot:1.0.19` / `z-boot-dependencies:1.0.20` / `z-boot-fleet:1.0.2` /
      `z-boot-parent:1.2.4` 全 206）—— 根聚合件 `z-boot` 的 1.0.20/1.0.21 是 404，但**没有任何 pom 指它**
      （子件都显式写 version、父链钉 1.0.19 那一格）⇒ 那不是缺陷，别去"补发根件"。
      ⚠ 量具口径又修过一次：属性名要连 `.version` 一起捕获再比（fleet 里键是 `z-cache.version`、
      引用是 `${z-cache.version}`，一边截一边不截就会每条都比成 no-op，"0 格落后"是这么假出来的）。
      剩下唯一活口是地板四点未拍（mysql 的 Boot exclusion / mybatis-spring / objenesis / kotlin-stdlib），
      那动的是 `z-boot-dependencies` 不是 fleet。
    - 跨仓 `com.zifang:*` 依赖**只数真实依赖、不数 DM 登记**（按根 `modules` 树判可达，再按
      `dependencyManagement` 区间分桶）：**15 处 / 8 种**，分三类才谈得上修：
      ① **就地换坐标**（发布件同 FQN）—— `z-meta` 3 处 + `z-webide` 2 处的
      `com.zifang:z-boot-{web,datasource}-starter`：clean-room A/B 实测，同一份不含 `com/zifang` 的
      本地仓库里改前 `z-meta-core` / `z-tool-webide-core` 都红在
      `Could not find artifact com.zifang:z-boot-datasource-starter:jar:1.0.0-SNAPSHOT`（webide 那份快照
      自己的 parent 又是 `com.zifang:z-boot-starter:1.0.0-SNAPSHOT`，第三级幻影），改后
      z-meta 三件 SUCCESS / z-webide root+6 件 SUCCESS(4:48)，版本一律交父链 `z-boot.version`=1.0.21 下发。
      换之前先比 jar 类集：本仓对 `com.zifang.z.boot.*` 的 import 只有 `ModuleDataSourceTemplate` 一处
      （两坐标同名），旧 datasource 独有的 `PageResult` 全仓零引用 ⇒ 换的是来源不是行为。
      ② **不能换**（换坐标=改代码）—— `z-ext` 的 `com.zifang:z-rpc-core`：旧快照 jar 83 个 class，
      中央 `io.github.yuku123:z-rpc-core:1.0.4` 只有 11 个，且 `ZRpcExtInvoker.java:3-5` 要的
      `RpcClient/RpcRequest/RpcResponse` 三个**都不在**新件里 ⇒ 这是 z-rpc API 迁移，不是 pom 手术。
      ③ **中央没有对应物** —— `z-opc` 6 处（`z-task-core`/`z-task-web`/`z-agent-mcp-core`/`-starter`）
      + `z-lc` 3 处（`z-agent-llm-gateway-core`）：`z-task` 整仓 groupId 还停在 `com.zifang`，
      `z-agent-mcp-*` / `z-agent-llm-gateway-*` 与已发布的 `z-mcp-*` / `z-llm-*` 是不同 artifact 名，
      且全仓 jar 扫描确认 `com.zifang.z.agent.llm.gateway.adapter.UnifiedRequest` 只在幻影快照里存在 ⇒
      要先进"整仓换 namespace + 首发中央"那一批（#31），别在消费者轮里顺手搬。
      另有**仅 DM 登记**的 `com.zifang` 格（z-opc 35 种 / z-ext 2 / z-lc 1 / z-meta 3 / z-webide 2）
      没有真实依赖。同批"归 vendoring 待裁"的 `z-boot-integration-starters/z-tool-webide-spring-boot-starter/`
      孤儿目录已于 2026-10-07 **裁成删除**（全仓零真实消费方，判据见「项目结构」那节那条）。
    - clean-room 怎么开才算数：`cp -R` 一份**不含 `com/zifang` 树**的本地仓库（现成的
      `/tmp/m2-zschedule-clean`），`-s repo1-settings.xml -Dmaven.repo.local=<那份>`，改前改后各跑一遍
      `mvn_gate.sh … clean package -DskipTests`；比"用 `~/.m2` 绿"硬得多，因为幻影正是被 `~/.m2` 遮住的。
      ⚠ 别把 `_frontend` 那一件算进结论：它要从 nodejs.org 下 node，本机那一跳能卡死，与坐标无关
      （本轮就为它把 z-meta 的验证改成 `-pl z-meta-api,z-meta-core,z-meta-web`）。

- **抬号判据（迁移过的仓必查，发中央之前）**：`python3 _doc/003_script/publish_bump_check.py`。
  它把盘上每件 `.flattened-pom.xml` 与**中央同号那份全文 pom** 逐坐标比依赖集合（不是 ranged GET，
  ranged 只拿 1 字节比不了内容）。中央 404 ⇒ `NEW`（首次发，不涉及抬号）；200 且逐字相同 ⇒ `SAME`；
  200 但面值动了 ⇒ `BUMP` —— **这一版号已经发不出去了**，只能抬 `revision`。2026-09-29 全量跑一遍
  （26 个已迁仓）：`NEW=35 / SAME=78 / BUMP=60 / SHAPE=16 / SKIP=3 / UNREAD=0`，16 仓至少一件 BUMP，
  最典型的一格就是 `z-util-core 1.0.10→1.0.13`（正是我们要的升级，但正因为升了才不能占着旧号）。
  z-util 这类 `resolveCiFriendliesOnly` 的仓要盯 `DM…格` 那一段：聚合根 pom 的版本表也是对外契约。
  **`REDUCED` 不是债**：用 maven-shade-plugin 的仓（实测 z-mist-sdk）实际上传的是 `dependency-reduced-pom.xml`
  而不是 `.flattened-pom.xml`（shade 把打进 fat-jar 的自家依赖从对外 pom 里摘了），所以"盘上有两格、中央没有"
  是设计而非漂移 —— 脚本同目录见到 reduced 文件就以它为准并单列 `REDUCED=`，否则会白抬一版。
  **`BUMP` 与 `SHAPE` 是两件事，别合并成一个数字**：`SHAPE` 只报"叶子 pom 带不带 `<parent>` 变了"
  （中央那份带 parent、本地 flatten 成自包含 ⇒ 依赖行从"由 parent 的 DM 补版本"变成写死），
  它不是面值漂。SHAPE 那一版同样发不动，但它的解法有**两条**（抬号 / 把 flatten 改回中央那一版的形状），
  而 BUMP 只有抬号一条 ⇒ 混在一起会得出"必须抬 16 仓"这种过强的结论。现测三处 SHAPE：
  `z-rpc` 12 格（中央那份叶子写着 `<parent>z-rpc:1.0.3</parent>`）、`z-oss` 3 格、`z-graph` 1 格；
  这三仓各自又都有真 BUMP 格（3/1/5），而 `revision` 是全 reactor 共用的 ⇒ 一仓之内只要有一格 BUMP
  整仓就得抬号，所以 SHAPE 在这三仓不额外加价。**它的用处是说清"使用方看到的契约形状变了"这件事**，
  那是裁定项，不是版本漂的连带效果，不能悄悄跟着批量发布走掉。
- 复跑步骤 1 那条命令，与基线 diff ⇒ 允许出现的差异**只有你明确决定要改的那几行**
  （试点那一轮的完整 diff 是 1 行：`z-cache-common 1.3.4 → 1.3.6`）。
  提坐标两边用**同一个** `grep -oE 'g:a:jar:v'`，别一个 4 段一个 3 段——那样比出来的
  "138 项变动"是格式差，不是版本漂。
- 干净机器复跑：`mvn -B -s z-boot/_doc/003_script/repo1-settings.xml -Dmaven.repo.local=<空目录> clean package`。
  用 `-s` 而不是 `-gs`：这样 `~/.m2/settings.xml` 整个作废，aliyun 镜像和 seenew 那个私有
  `nexus` profile 都不会注入，只有 repo1 说话。
  这一步才是迁移的目的本身——本机 `~/.m2` 里有旧 parent 时，"换台机器构建不起来"是测不出来的。
- ⚠ **基线那遍和迁移后那遍必须串行，不能并行**。z-vector 那一轮把 `HEAD~1` 与 `HEAD` 两条
  `mvn clean package` 同时发出去，两边都在 `ZVectorConfigContractTest` 报**一模一样**的
  5 条错（10 run / 1 failure / 4 errors），看着像"这仓本来就红"，其实是两边都要绑
  **写死的** 6334（`ZVectorProperties` 的默认端口）互相踩掉；这台机器还常年跑着平台进程，
  占着 6334/6379/8091/8888/9085/9090/12888/18180/20880。见到
  `BindException: Address already in use` 先 `lsof -nP -iTCP:<port> -sTCP:LISTEN` 认人，
  **别去 kill 在跑的服务**；要判"迁移有没有伤到测"，就在**两边同一条命令里排掉同一个测类**
  （`-Dtest='!XxxTest' -Dsurefire.failIfNoSpecifiedTests=false`），再把这个测类单独串行跑一遍对比。
- 顺手回读每份 `.flattened-pom.xml`：判据是**和本仓中央上那一版对得上**（见步骤 7 的三种形状），
  自包含形状的仓要求 `<parent>` 计数 0、不含 `com.zifang`、不含悬空 `${...}`；
  本来就发带 `<parent>` 的仓（`z-skill` 那一类）叶子件带 `<parent>z-skill:x.y.z</parent>` 是对的，
  但**根 pom 的新 parent 必须落在 repo1 上读得动**，这条由下一遍复跑覆盖，不靠肉眼。

### 聚合器与独立工程（根 + 5 个文件夹）

- `z-boot`（**根，1.0.19 起没有 `<modules>`**，只带 plugin 版本、`central` profile、flatten 配置；它是**发布用** parent）
- `z-boot-starter`（基础 starter 聚合：base / web / datasource，3 条 active `<module>`）
- `z-boot-integration-starters`（集成 + L3 聚合 starter 聚合，20 条 active `<module>`）
- `z-boot-dependencies` / `z-boot-fleet` 两个 BOM 文件夹 + `z-boot-parent` 各是独立工程，都不聚合任何人
  （注意 `z-boot-parent` 是**消费用** parent，和上面那个"发布用"根 pom 不是一个东西：根只管发布口径，
  parent 管的是使用方拿到什么）

五个文件夹（+ 根）都是**独立可发**的 Maven 工程：`<parent>` 和自己的 `<version>` 都写字面量（不再有
`${revision}`），所以 `mvn deploy -f <文件夹>/pom.xml` 只发那一个文件夹。

---

## ✨ 核心能力

### L3 中间件聚合（一行集成）
- ✅ **19 个聚合 starter**（上面那张表逐行实测），把已发布的 z-* 中间件包装成 `z-boot-*`；
  `z-boot-integration-starters` 下现在是 19 个 `<module>`（2026-10-06 起：原先多出的第 20 个
  `z-boot-jackson-starter` 已删除，内容内化进 `z-boot-starter/z-boot-web-starter`）
- ✅ **每个 starter 只做"传递依赖"这一件事**：
  - 引入对应 L3 坐标作为 transitive dependency（19/19 有，pom 抽取实测）
  - ~~暴露统一的 `z.{pkg}.enabled` 开关（默认 false）~~ **这条以前是编的**：开关名、默认态一律由 L3 自己定，
    z-boot 这层只有 `z-boot-ctc-starter` 自己挂了开关（`z.boot.ctc.enabled=true`，
    `ZBootCtcAutoConfiguration:27`，实测全仓 java 里 `@ConditionalOnProperty` 仅此 1 处命中——
    注意它用的是第四种命名 `z.boot.ctc`，和 L3 侧的 `z.ctc`/`zmq`/`z-msg` 都不同）；
    逐行实测见上表最后一列
  - **marker class 不是 19/19 都有**：**9 个** starter 有 `com/zifang/z/boot/{pkg}/ZBoot{Pkg}AutoConfiguration.java`
    （config / cache / mq / gw / kb / vector / graph / rpc / oss——纯占位类，没有 `@AutoConfiguration` 注解，
    也没写进任何 `spring.factories`——实测 z-boot 里只有
    `z-boot-ctc-starter` 与 `z-boot-web-starter` 两个模块注册了自动装配），
    `z-boot-script-starter` 是**第十个有 marker 的、但换了个命名**（`com/zifang/z/boot/script/ZBootScriptStarter.java`，
    28 行、`public final class` + 私有构造、0 注解、`src/main/resources` 整个目录都没有 ⇒ 不注册任何 bean），
    `z-boot-msg-starter` / `z-boot-schedule-starter` 只有 `package-info.java`，
    `z-boot-llm/mcp/skill/agent/bot/agent-proxy-starter` 同样**只有 `package-info.java`**（6 个）——
    现读 repo1 的 `z-boot-llm-starter-1.0.21.jar` / `z-boot-msg-starter-1.0.21.jar`：2.8~2.9 KB，
    里面只有 1 个 `package-info.class` + `META-INF/maven/…`，没有任何自动装配类；
    `z-boot-cache-starter-1.0.21.jar` 同尺寸但带 `ZBootCacheAutoConfiguration.class`（占位 marker，同样不注册 bean）
- ✅ **L3 版本统一由 `z-boot-fleet` 的 `<z-*.version>` property 管理**（1.0.19 起；此前在根 pom），
  改版本 = 改 `gen_fleet_bom.py` 的 `FAMILIES` 表后 `--write` 重算，**不手改 pom**。
  1.0.18 及以前是"根 property + `z-boot-integration-starters` 的 36 行 dm 写 `${z-*.version}`"
  （2026-09-26 之前有两处漏网的字面量/错 property：`z-oss-common` 钉死 `1.0.1`、`z-ctc-web` 钉
  `${project.version}`（= z-boot 自己的 `<revision>`，跟 z-ctc 的发布节奏无关，repo1 上那个号根本不存在），
  两处都已接回 `${z-oss.version}` / `${z-ctc.version}`）
  - ⚠ **同一类坑还有"子 pom 里再抄一份 property"**：`z-boot-msg-starter/pom.xml` 和
    `z-boot-schedule-starter/pom.xml` 各自写过 `<z-msg.version>` / `<z-schedule.version>`，
    **子 pom 的 property 会遮蔽父 pom 的**——1.0.15 那次只抬根 property 时，`dependency:tree`
    实测仍解析到 `z-msg-web:jar:1.0.0`（而且 msg 那份副本自己的注释写着"须与根 pom 同步"）。
    两份副本已在 `a6035e4` 删掉。判据：改完 property 必须跑 `dependency:tree` 从 **stdout** 读实际落点，
    "flatten 之后子 pom 要自包含"不是留副本的理由——flatten 折的本就是**生效值**。
    （地板 `<properties>` 里还有这种 property 副本 —— DM 条目钉的是字面值、同名 `<x.version>` 只是死副本；
    动它们会改到发布件字节，尚未处理。行号随抬号会漂，所以这里不写行区间，按 property 名找）
    1.0.19 里 msg/schedule 那两条**依赖级**的 `${z-msg.version}` / `${z-schedule.version}` 也删了（版本改由
    fleet 的 dm 供给），因为 property 已经不在父链上，留着 Maven 当场报 "must be a valid version"
    —— 第二遍构建失败就是这么炸出来的。

### 第三方版本权威（BOM）
- ✅ **这套分工已经量过**（现发行：deps 1.0.20 / fleet 1.0.4 / parent 1.0.26）：
  `z-boot-dependencies` dm **155 条**（字面 108 / property 42 / import 5），
  其中 `io.github.yuku123` 坐标 **0 条**；`z-boot-fleet` dm **175 条**，其中 `io.github.yuku123` **175 条**
  （全部 `${z-*.version}`，字面 0）；`z-boot-parent` dm **24 条**，全是 `io.github.yuku123` 的 z-boot 自家坐标
  （1 条 `z-boot-fleet` import + 22 条自家 starter/base）。
  floor 与 fleet 坐标空间不相交 ⇒ 并列 import 不打架。
  下面那批 132/133 的读数是 **1.0.16 发布件**的历史账，别拿来当现值。
- ✅ **z-boot-dependencies** 锁的是**第三方**版本，不是 z-* 的版本锁入口
  （实测：BOM 的 `<dependencyManagement>` 里 `z-boot-*` 坐标 **0 条**，见上面「5 分钟接入」的 ⚠）
- ✅ **132 条受管依赖**（2026-09-26 在 **repo1 的 1.0.16 发布件**上逐条解析 `<dependencyManagement>`
  得到的分解）：**119 条钉的是字面版本**（其中 2 条是 `scope=import`）+ **13 条钉的是 `${...}` property**
  = 132，条数自洽。内容如 spring-boot-dependencies 2.7.12 / jackson-databind 2.18.6 /
  mybatis-plus 3.5.7 / druid 1.2.23 / log4j2 2.25.4 / commons-lang3 3.18.0
  （早先这里写的是"115 + 14 + 2 = 131 / 共 133"，那 2 条 `import` 本来就带字面版本、被重复数成了另一类，
  分解对不上总数；1.0.16 起按上面的口径重数）
- ✅ **1.0.16 修掉了一个对外失效的缺陷**（这是发 1.0.16 的唯一目的）：
  1.0.15 及之前，外部工程 import `z-boot-dependencies` 后有 **4 条**受管项解析不出来——
  `io.github.yuku123:z-graph-{api,core,protocol}`（`${z-graph.version}` 只定义在根 pom 里）和
  `com.oracle.database.jdbc:ojdbc6`。症状不是"没锁住"，是 Maven **当场拒读整份 BOM**：
  `'dependencies.dependency.version' for io.github.yuku123:z-graph-api:jar is missing`，
  定位到 BOM pom 第 977 行；同一支探针把坐标换成钉字面版本的
  `org.springframework.boot:spring-boot-configuration-processor` ⇒ 正常解析出 2.7.12（阳性对照）。
  成因在发布机制：BOM 用 `resolveCiFriendliesOnly`，占位符**原样**留在发布件里（flatten 文档原话
  "keep the dependencyManagement as-is without resolving parent influences"），指望父 pom 给出 property，
  而根 pom 用 `oss` 模式发布成 37 行、**`<properties>` 一个都没有** ⇒ 链条断在中间。
  所以这个缺陷在**仓内永远看不见**（reactor 里父 pom 是真的，property 解析得动）。
  ⚠ **早先这里写的"14 条都失效"是错的**：那 14 条 `${...}` 里有 **10 条**的 property 就在 BOM
  自己那 110 条 `<properties>` 里，外部 import 者解析得到；真正失效的是 4 条。数错的原因是把
  "版本带 `${}`"当成了"对外失效"，没逐条回查 property 定义在哪。
- ✅ **修法 = 让发布出去的父 pom 带上 `<properties>`**（`z-boot/pom.xml` 的 flatten 配置加
  `<pomElements><properties>keep</properties></pomElements>`）。为此试过又否掉的三条路留档：
  `flattenMode=bom` 会把 `<parent>` 剥掉、占位符一条不归零；
  `<pomElements><dependencyManagement>interpolate</…>` 构建成功但 13 条占位符**依旧在**；
  写 `resolved` 连构建都进不去——`ElementHandling` 的合法取值实测只有
  `flatten / expand / resolve / interpolate / extended_interpolate / keep / remove`（`javap` 读 Enum）。
  即"占位符归零但不吞 import"这一档插件里没有现成档 ⇒ 不改 BOM，改**父 pom 该发布成什么样**。
  实测效果：`z-boot-1.0.16.pom` = 69 行 / **30 条 property**（含 `z-graph.version=1.0.5`），
  对 1.0.15 的 37 行 / 0 条。只加 `<properties>`、不顺手展开占位符，是这套里改动最小的一档
  （`flattenMode=bom` 产出的根 pom 与之逐字节相同，但会顺带换一整套元数据处理规则，没必要）。
  一次性对账（空仓、隔离 repo，跑的是**上传的那批字节**）：无版本声明 `z-graph-api`
  ⇒ 对 1.0.15 拒读、对 1.0.16 解析出 **1.0.5**；`ojdbc6` 现在给的是消费者自己 pom 上那句
  honest 的 "version is missing"，而不是一份坏掉的 BOM。
- ⚠ **这条修法有个连带效应，发布件形状变了**（别拿行数当"没被动过"的尺）：根 pom 的
  `<build><plugins>` 里那份 flatten `<configuration>` 会被 BOM 模块**继承**，于是 BOM 那遍
  从"保留注释的原始 XML 支路"切到了模型写入器 ⇒ repo1 的 BOM 从 1011 行变 **889 行**、
  XML 注释 **2153 字节 → 0**。A/B 实测（同一份 HEAD 树，唯一差别是有没有那段 `pomElements`）：
  加 ⇒ 889 行 / 0 注释字节，且产物与 repo1 上 1.0.16 的 BOM **md5 逐字节相同**
  （`c6e4141d6b1e41a65a4a0828ff0acbb6`）；去掉 ⇒ 1009 行 / 2366 注释字节（这是 1.0.16 那棵树的读数，
  仓内现在因下文那条"删 7 条 property 复制件"是 1005 行）。两遍
  `<dependencyManagement>` 都是 132 条、逐条对得上，实质差别只有 `nacos-config` /
  `flowable-…-process` 两条 `<version>` 尾部的空白被规范化掉。
  其余 25 个子模块的发布件形状，逐个 diff 1.0.15/1.0.16 量过（27 个 pom 全部成对比过，不是抽样）：
  **每个 pom 多出的恰好是它自己在源码 pom 里声明的那几条 property**——22 个模块是 3 条
  （`maven.compiler.source` / `maven.compiler.target` / `project.build.sourceEncoding`，每个 pom
  都自己写了这三条）、`z-boot-base` 4 条（多 `log4j2.version`）、`z-boot-jackson-starter` 4 条
  （多 `jackson-databind.version`）、`z-boot-datasource-starter` 6 条（多 `druid/mysql/log4j2.version`）、根 pom 30 条（+1557 B）；其余行逐字节同。
  对外新暴露的 129 条去重 property 键值（27 个发布件的 `<properties>` 段合计 274 **行** = 220 条条目
  + 每份 pom 那两行标签），
  按凭证类词（password/secret/token/apikey/credential/…）和内网主机类词（`192.168.`/`localhost`/
  `http://`/…）扫 = **0 命中**（按 property 条数分：22 个模块 3 条、`z-boot-base` 4 条、
  `z-boot-jackson-starter` 4 条、`z-boot-datasource-starter` 6 条、`z-boot-dependencies` 110 条、根 pom 30 条；
  同一批 1.0.16 发布件的 `<dependencyManagement>` 里 `io.github.yuku123` 受管坐标合计 3 条，全在 BOM 那份里）。
  这把尺的阳性对照是当场喂它两支必然该红的合成行
  （一支 `<db.password>` 带假口令、一支 `<repo.url>` 带 `192.168.` 开头的内网地址；两条原文留在量具里，
  不往公开 README 抄）⇒ 都命中，所以那个 0 不是"正则写空了"。
- ⚠ **`com.oracle.database.jdbc:ojdbc6` 那条受管项已在 1.0.16 删除**（133 → 132 条）。它钉的是
  `${oracle6.version}`，而这个 property **全仓从未定义过**（首笔提交 `2b17fb9` 起就是死的）——
  所以它不是"对外失效"，是对内对外都从来没生效过，谁撞上都是 Maven 拒读整份 BOM。
  留了一条注释说明为什么这里空了。删它的判据是机械的：受管项的 property 在 BOM 自身 + 父链里
  都找不到 ⇒ 死项。
- ✅ **BOM 自己那份 `<properties>` 里 L3 Agent/AI 的 7 条复制件已删**（2026-09-26，仓内 1009 → 1005 行）。
  判据同样是机械的而不是"看着没人用"：这 7 个键（`z-agent-kernel` / `z-llm` / `z-mcp` / `z-skill` /
  `z-agent` / `z-bot` / `z-agent-proxy`）在 BOM 文件内各只出现 **1 次 = 只有定义**，而引用它们的
  `z-boot-integration-starters/pom.xml:269-294` 父链是**根 pom**（根 pom 91-97 行本来就有一条同值的），
  且 `<scope>import</scope>` 只搬 `dependencyManagement`、不把 property 借给导入方 ⇒ 复制件空转。
  ⚠ 上面两处行号是 **1.0.16 的形状**：1.0.19 起聚合 pom 的整段 `<dependencyManagement>` 已经删掉
  （现读 85 行 / 0 条受管项），这 7 格现在由 `z-boot-fleet` 的 `<z-*.version>` 管，别再回聚合 pom 找。
  两侧都实测过：改前/改后 `help:effective-pom`（BOM 与 `z-boot-llm-starter` 两个模块）**逐字节同**
  ⇒ 仓内解析零影响；发布侧新构建的扁平件 889 → **882 行**、property **110 → 103 条**，
  少掉的正好是那 7 个键、`<dependencyManagement>` 规范化后逐条同 ⇒ 对外也只是少 7 个没人能读的键。
  ⚠ 这条只落在仓里：**repo1 上的 `z-boot-dependencies:1.0.16` 仍是 110 条**，要等下一次发布才变。
- ✅ 这条"外部 import 者能不能解析"有闸：各仓的 `_doc/003_script/verify_central.sh`
  （对真实 Central 跑，见下面「集成测试覆盖」；原 `ZBootBomExternalResolutionIT` 随
  `z-opc/z-middleware-integration-test` 一并删除）。
- ✅ 自研 L3 里目前**只有 z-graph 的三个坐标**（引擎侧 `z-graph-{api,core,protocol}`，2026-09-26 补进）
  进了这份 BOM；**连 `z-graph-spring-boot-starter` 本身都不在**，其余 z-* 也仍只在
  `z-boot-integration-starters` 里钉，import 这份 BOM 的消费者拿不到约束
- ✅ 业务方对**第三方**依赖**禁止**自己声明版本号（由这份 BOM 锁）；
  但对 `z-boot-*-starter` 和无 BOM 约束的 L3 坐标，**必须自己写 `<version>`**
  ——实测无版本声明会被 Maven 直接拒读（见「5 分钟接入」的 ⚠），这条以前写反了

### 零 z-opc 内部依赖
- ✅ **reactor 里的 22 条 active `<module>` 都不依赖** `com.zifang:z-opc` (monorepo 内部 parent)——
  分解：根 **0**（1.0.19 起根 pom 没有 `<modules>`）+ `z-boot-starter` 3 + `z-boot-integration-starters` 19
  （尺：`grep -cE "^\s*<module>"` 三个 pom 相加 = 0+3+19；1.0.18 及以前是"根 3 + 3 + 20 = 26"，
  其中 20→19 是 2026-10-06 删 `z-boot-jackson-starter` 那一刀）。
  全仓 `--include=pom.xml` 找**真坐标位** `<groupId>com.zifang`（剥掉 XML 注释后按 Maven 的坐标位取数）：
  **0 条**。此前那 4 条全在未进反应堆的 `z-tool-webide-spring-boot-starter/pom.xml`，该目录 2026-10-07 已删（见下条）。
  另有 1 个 pom 在**注释文字**里出现 `com.zifang`（script-starter 说 z-script 的包名
  `com.zifang.z.script`）——那不是坐标，别拿"grep 到 com.zifang"当缺陷
- ✅ **树上不再有"盘上有 pom 但未进 `<module>`"的目录**：2026-10-07 删除
  `z-boot-integration-starters/z-tool-webide-spring-boot-starter/`（3 个文件，git 可复原）。
  它停在命名空间迁移之前：`<parent>` 与自身 `<version>` 都写死 `1.0.1`（聚合器早已 1.0.25）、
  DM 用 `${project.parent.version}` 去 import `z-boot-dependencies`（那一格 repo1 上是空的）、
  三条 `z-tool-webide-*` 依赖无人供版本（fleet 22 族里没有 webide 格）⇒ 放开那行 `<module>`
  会让整个 reactor 读不起 pom（2026-09-26 本机复跑 `mvn -B -o validate` rc=1、5 条 ERROR）。
  **删而不是修**的理由有两条：全仓零真实消费方（`z-opc/pom.xml` 只有 6 条 `dependencyManagement`
  死行，没有任何模块 `dependencies` 它），且 webide 的自动装配本就归被 bind 的仓 ——
  `z-webide/z-tool-webide-web` 自带 `META-INF/spring.factories`。将来要挂 webide starter，
  按 `_doc/001_arch/AGENTS.md`「新增 starter」从头开一个，别复活那份旧 pom
- ✅ **可独立发布到 Maven Central**——现发行 train（2026-09-29）：根 `z-boot:1.0.19` +
  `z-boot-dependencies:1.0.20` + `z-boot-fleet:1.0.4` + `z-boot-parent:1.2.4` +
  两个聚合器与 22 个 starter/base 全 `1.0.25`；29 个坐标的 `.pom` 逐件对 repo1 发 ranged GET 全 206
  （判据脚本、注入对照与历史口径见上面「已发布到 Maven Central 的所有模块」那段）

---

## ⚙️ 实用 Case（生产场景）

### Case 1: 业务方全栈（一行 import 一个能力）

依赖形状就是上面「🚀 5 分钟接入 · 方式一（只 import BOM）」那一份
（BOM import + 每个 `z-boot-*-starter` 自带 `<version>`），这一格以前抄了第二份、
下面「模块结构 → 用法」抄了第三份 ⇒ 2026-09-26 三份收敛成那一份真源，别再往回抄。
按场景在真源那份的 `<dependencies>` 里增删就行，全 19 个 L3 聚合 starter 逐个列在
「z-boot-* 聚合 starter（19 个）」那张表里。业务方全栈常见的一档：`web` + `datasource`
+ `jackson`，再按需挂 `cache` / `mq` / `rpc` / `config` / `oss`。

### Case 2: 单独用某个 starter（外部开发者）

```xml
<!-- 我只要 z-cache 客户端, 不要全套 -->
<dependency>
    <groupId>io.github.yuku123</groupId>
    <artifactId>z-boot-cache-starter</artifactId>
    <version>1.1.2</version>
</dependency>
```

### Case 3: 在 L3 starter 中用 BOM 锁第三方版本（不引入 z-boot 内部坐标）

```xml
<!-- L3 starter 可以依赖 z-boot-dependencies BOM, 但**绝不**依赖 z-boot-base / z-boot-web-starter -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.github.yuku123</groupId>
            <artifactId>z-boot-dependencies</artifactId>
            <version>1.0.20</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### Case 4: 通过 z-boot-* 启动 RAG 知识库

```xml
<dependencies>
    <dependency><groupId>io.github.yuku123</groupId><artifactId>z-boot-web-starter</artifactId><version>1.1.2</version></dependency>
    <dependency><groupId>io.github.yuku123</groupId><artifactId>z-boot-kb-starter</artifactId><version>1.1.2</version></dependency>
    <dependency><groupId>io.github.yuku123</groupId><artifactId>z-boot-vector-starter</artifactId><version>1.1.2</version></dependency>
    <dependency><groupId>io.github.yuku123</groupId><artifactId>z-boot-cache-starter</artifactId><version>1.1.2</version></dependency>
</dependencies>
```

---

## 🏗️ 项目结构

```
z-boot/
├── pom.xml                          # 发布用 parent (Central namespace) — 1.0.19 起无 <modules>，只管 plugin 版本 / central profile / flatten
├── （z-boot-dependencies/ 已退役）   # 第三方版本 BOM：1.0.19 起其职责并入 z-boot-parent 的地板，目录已从本仓移除
├── （z-boot-fleet/ 已退役）          # 兄弟仓 z-* 版本 BOM：职责并入 z-boot-parent 的 import，目录已从本仓移除
├── z-boot-parent/                   # 消费入口 parent（270 行）：继承地板 + import fleet + 23 条 z-boot-* 自家件 + Java 8 pluginManagement
├── z-boot-starter/                  # 基础 starter 聚合
│   ├── z-boot-base                  # Log4j2 门面
│   ├── z-boot-web-starter           # Web + Log4j2 + z-meta 自研 OpenAPI
│   └── z-boot-datasource-starter    # Druid + MyBatis-Plus + mysql
└── z-boot-integration-starters/     # 集成 starter 聚合 (20 个 active <module>)
    ├── z-boot-cache-starter         # ← L3 聚合
    ├── z-boot-mq-starter            # ← L3 聚合
    ├── z-boot-gw-starter            # ← L3 聚合
    ├── z-boot-kb-starter            # ← L3 聚合
    ├── z-boot-vector-starter        # ← L3 聚合
    ├── z-boot-graph-starter         # ← L3 聚合
    ├── z-boot-rpc-starter           # ← L3 聚合
    ├── z-boot-oss-starter           # ← L3 聚合
    ├── z-boot-schedule-starter      # ← L3 聚合
    ├── z-boot-msg-starter           # ← L3 聚合
    ├── z-boot-script-starter        # ← L3 聚合 (1.0.15 才进反应堆)
    ├── z-boot-config-starter
    ├── z-boot-ctc-starter
    ├── z-boot-llm-starter
    ├── z-boot-mcp-starter
    ├── z-boot-skill-starter
    ├── z-boot-agent-starter
    ├── z-boot-bot-starter
    └── z-boot-agent-proxy-starter
（另有 `LICENSE`（MIT）与 `_doc/`，`_doc/` 全清单见文末「文档目录」）
```

> **1.0.19 是拓扑改动**，不是又一个版本号：以前根 pom 是"顶层聚合"（`<modules>` 挂 3 个文件夹 + 兄弟仓版本
> property 全住在这里），现在根只是 parent，五个文件夹各自独立成工程、各带字面版本。发版按文件夹发
> （`_doc/003_script/deploy_maven_center.sh publish <folder>`），兄弟仓抬一格**不必再动 floor BOM**
> （那里那些第三方一个字都没变）。但 fleet 自己是一次新的发布，而 fleet 的版本号在别处是按字面写死的
> （`z-boot-parent` 的 `<z-boot-fleet.version>` + 22 份 starter pom 里那句字面 `import z-boot-fleet:<号>`），
> 所以要让走 parent / 走 starter 的消费者真吃到新格，还得连着重发 parent 与 starter ⇒
> 一次发版按 root→deps→fleet→parent→starter→integration 的顺序整条跑（见「发布」那节）。

> 上面这棵树与各 pom 的 active `<module>` 是**逐名对过账的**：`~/.cache/zboot-1016/tree-vs-modules.py`
> 剥掉 XML 注释后取 `z-boot-starter` 3 + `z-boot-integration-starters` 19 条，与树里的名字求双向差集
> ⇒ **双向 0 差**；同一条尺报出"磁盘上有 pom 但未进 `<module>`"= **0 个**
> （此前那 1 个是 webide 残骸，2026-10-07 已删，见下面那条）。
> 造这把尺时它先假红了两次：注释里也写着 `<module>`（不剥就把排除掉的模块算成在反应堆里），
> 以及树的第一行 `z-boot/` 没有 `├──` 前缀（漏了它反报"树漏画"）。阳性对照：内存里抹掉
> `z-boot-script-starter` 一个名字，尺当场报出它。对不上是迟早的事，所以判据留在仓外、不靠眼睛。
> ⚠ 1.0.19 起这条尺**不再对根 pom 跑**（根没有 `<modules>` 了），"根 3 条"那个读数只属于 1.0.18 及之前。

> **`z-tool-webide-spring-boot-starter` 已于 2026-10-07 删除**（3 个文件，git 可复原），上面那条尺的
> "未进 `<module>`"因此从 1 个归 0。删的理由与"将来怎么重开"记在 `z-boot-integration-starters/pom.xml`
> 那段注释里；一句话版：它 `<parent>` 与自身 `<version>` 写死 `1.0.1`（聚合器早已 1.0.25）、DM 按
> `${project.parent.version}` 去 import 一个 repo1 上并不存在的 `z-boot-dependencies:1.0.1`、三条
> `z-tool-webide-*` 依赖无人供版本（fleet 22 族里没有 webide 格），而**全仓零真实消费方**
> （`z-opc/pom.xml` 那 6 条只是 `dependencyManagement` 死行，没有任何模块 `dependencies` 它）
> ⇒ 修它不如从头开一个，何况 webide 的 `META-INF/spring.factories` 本就在被 bind 的那个仓里
> （`z-webide/z-tool-webide-web`）。
> ⚠ 给下一把尺留一条量具教训：这个残骸在 `z-boot-integration-starters/` 下面、不在仓根，
> **只扫顶层目录的尺会报"零个未进反应堆"** —— 尺必须递归找 `pom.xml`。
> （另一条 `z-boot-script-starter` 的排除理由 2026-09-26 实测是假的——空仓
> `dependency:resolve io.github.yuku123:z-script-web:1.0.0` `BUILD SUCCESS`、落地 16 个
> `io.github.yuku123` jar（其中 z-script 自己的三个坐标 core/engine/web 都在），所以 1.0.15 已补进
> `<modules>` 并发布。）

---

## 🔧 高级

### 升级 z-boot / L3 中间件版本

**1.0.19 起分两处**，按你要抬的是哪一类版本选：

- 抬**第三方**（spring / jackson / druid / netty / log4j2 …）→ 改 `z-boot-dependencies/pom.xml`，发 `publish z-boot-dependencies`（+ 需要重发引它的 starter）。
- 抬**兄弟仓 `z-*`**（z-cache / z-mq / z-llm / z-graph …）→ **不要手改 pom**，改 `_doc/003_script/gen_fleet_bom.py` 里的 `FAMILIES` 表 + `FLEET_VERSION`，`--write` 重算后发 `publish z-boot-fleet`；地板 BOM 不用动。⚠ 但 fleet 的版本号在别处是**字面写死**的（`z-boot-parent` 的 `<z-boot-fleet.version>` + 22 份 starter pom 里那句字面 `import z-boot-fleet:<号>`），所以要让走 parent / 走 starter 的消费者吃到这一格，还得连 parent 与 starter 一起重发（现读 fleet 内容变了就必须抬 fleet 号：Central 不许覆盖，`FLEET_VERSION` 那格脚本会回读 repo1 确认它还是空的）。
  **这一条"只做一半"现在有闸了**：`bash _doc/003_script/verify_central.sh` 的第 5 段
  （`fleet_inline_check.py`）逐件回读 repo1 上 starter 发布件里内联的兄弟版本，与 fleet 源码当前格对账；
  单独跑 `python3 _doc/003_script/fleet_inline_check.py`。只抬 fleet 号不重发 starter，这一段就红。

> 🕳 **web-starter 的洞：一条依赖引发两个症状，2026-10-06 才连根拔掉**
>
> `13154be`（2026-10-04）给 `z-boot-web-starter` 加了"依赖 `z-boot-jackson-starter`、不写版本"的一条，
> 注释说版本由 `z-boot-parent` 的 `${z-boot.version}` 供 —— 但 `z-boot-web-starter` 的 parent 链是
> `z-boot-starter` → 根 `z-boot`，**根本不经过 `z-boot-parent`**，而 fleet 的 pom 里明写了
> "z-boot 自家的 `z-boot-*-starter` 不在这里"。同一条依赖先后以**两个完全不同的面目**报错：
>
> | 阶段 | 症状 | 真因 |
> |---|---|---|
> | 症状一 | `dependencies.dependency.version for z-boot-jackson-starter is missing`，模块**根本读不起来** | 版本没处供给（HEAD 实测复现：2026-10-04 起就一直编不过） |
> | 症状二（补上版本后才暴露） | `Could not find artifact z-boot-jackson-starter:jar:1.0.23` / `Could not find artifact z-boot-web-starter:jar:1.0.23` | **两个发布容器互相依赖**：web-starter→jackson-starter 在 integration 容器，而 script / msg / schedule 三份集成 starter→web-starter 在另一个容器。Maven 不跨 reactor 排序 ⇒ 先发哪个都过不去 |
>
> 为什么第一个症状一直没被发现：线上 `z-boot-web-starter-1.0.22.pom` 里压根没有这条依赖 ——
> 它加进去之后 `z-boot-starter` 容器就再没发出去过，所以这个洞一直躺着，直到要发 1.0.23 才撞上。
>
> **修法（试过两种，第三种才对）**：
> ① 在 `z-boot-starter` 加 `<dependencyManagement>` import `z-boot-parent` —— 能编过，
>    但 import 不支持 `<relativePath>`，等于凭空加一条"parent 必须先于 starter 发"的顺序约束；
> ② 给依赖补字面版本 —— 能编过，但把版本又写死一份，正是上面要消灭的东西；
> ③ **把 Jackson 规则内化进 `z-boot-web-starter` 本身**（`GlobalJacksonConfig` + `META-INF/spring.factories`
>    搬进本模块 `src/main`），`z-boot-jackson-starter` 模块整体删除。
>    依赖图回到一条直线：**jackson 规则（在 web-starter 内）→ web → script/msg/schedule**，
>    两个症状一起消失，也不用给发布加任何顺序约束。
>
> 两条可迁移的教训：
> - **"这条不变式该由谁保证"要先查权威声明在哪，别照注释的直觉补版本号。**
> - **一个缺陷常有不止一个症状，且后一个症状往往不是前一个的简单延续。**
>   症状一（读不起）是"缺版本"，补上版本后它没消失、只是**换了个面目**变成症状二（解析不到件）。
>   只修到"错误信息消失"就收工，会把同一个结构缺陷留在原地，下一轮抬号换个地方炸。
>   ⇒ 症状消失后要重新确认**结构**是不是真的对了，而不是错误文本不见了就算完。

> ✅ **这笔 fleet 抬号账已于 2026-10-06 清完**（下面保留发现它的过程与当时的实测读数）
>
> `cd3cfea` 把 `z-boot-fleet` 抬到 **1.0.2** 并已发布，但只改了 fleet 自己的 pom 和
> `z-boot-starter/z-boot-web-starter` 一处，**其余 22 个 starter、`z-boot-parent`、
> 以及 `gen_fleet_bom.py` 的 `FLEET_VERSION` 全都还停在 1.0.1**：
>
> | 位置 | 当时（1.0.2 那轮） | 现在（1.0.4 那轮） |
> |---|---|---|
> | `z-boot-fleet/pom.xml` 自身 | 1.0.2 | **1.0.4** ✅ |
> | **22** 份 starter 的字面 `import z-boot-fleet:<号>` | 21 份 1.0.1 + 1 份 1.0.2 | **全部 1.0.4** ✅ |
> | 那 22 份 starter 自身版本 + 各自 `<parent>` | 1.0.22 | **1.0.25** ✅ |
> | `z-boot-parent` 的 `<z-boot-fleet.version>` | **1.0.1** ❌ | **1.0.4** ✅ |
> | `z-boot-parent` 自身版本 | 1.0.23 | **1.0.26** ✅ |
> | `gen_fleet_bom.py` 的 `FLEET_VERSION` | **1.0.1** ❌ | **1.0.4** ✅ |
> | `gen_fleet_bom.py` 的 `FAMILIES`（**全 25 族**） | z-kb 1.0.5 / z-util 1.0.14，另 5 族也落后 | **25/25 与现实一致** ✅ |
>
> 顺带把 `z-camuda` 改名（`z-wf` → `z-camuda`）的尾巴也收在这里：fleet 重算后管 **193** 个坐标，
> `z-camuda-core` / `-starter` / `-web` 都在列，**零 `z-wf-*` 残留**。
>
> 当时记下的三个后果，现在逐条对账：
> 1. ~~**抬 fleet 不会传播给那 22 个 starter 的消费者**~~ ⇒ 已解：22 份 starter 全部重发、
>    字面 import 指向当版，走 starter 的消费者现在能解析到 **z-kb 1.0.7**（本地实测传递解析成功）。
> 2. ~~`gen_fleet_bom.py --write` 被守卫零挡住、退回码 3 卡死~~ ⇒ 已解：`FLEET_VERSION` 抬到当版，
>    重新 `--write` 全套守卫过、正常落盘。
> 3. ~~`verify_central.sh` 抓不到内容陈旧~~ ⇒ 已解：补了第 4 段「发布件内容比对」（见下节），
>    它当时正是靠这一段把 fleet 1.0.2 判红的（线上仍管 `z-wf-*`、`<z-kb.version>` 1.0.5、
>    `<z-util.version>` 1.0.16）。
>
> **教训（别再犯）**：fleet 的版本号在**五个地方**字面写死 —— `FLEET_VERSION`、parent 的
> `<z-boot-fleet.version>`、22 份 starter 的字面 import、那 22 份 starter 自身版本**与它们各自
> `<parent>` 里的版本**、parent 的 `<z-boot.version>`。抬 fleet 意味着**五处同抬并一起重发**。
> `FAMILIES` 那条独立：它是**手维护**的表，不跟兄弟仓发版自动前进 ⇒ 见下面「FAMILIES 的陈旧从没被看见过」。
>
> **「FAMILIES 的陈旧从没被看见过」—— 这一条比上面那条更值得记**
>
> 2026-10-06 清这笔账时，我只修了**自己踩到的**两族（`z-kb` 1.0.5→1.0.7、`z-util` 1.0.14→1.0.18）。
> 事后拿全表一量才发现**还有 5 族落后**，其中 `z-gw 1.0.6` / `z-config 1.0.10` 早就在中央上了
> （metadata `release` 就是那个值），不是"晚了一步"，是**从来没被看见过** ——
> 每一族只有"人碰巧走到"才会被发现，而没人依赖它们，所以没人走到。
> 更要命的是：这种陈旧在所有现有闸门里**全是绿的**（fleet 一切正常、内容比对一致、
> 29→28 个构件全部可拉），因为那些闸门量的都是"发出去的件对不对"，没有一件量"发出去的是不是最新的"。
>
> ⇒ 所以 `gen_fleet_bom.py` 现在每次都跑一遍**陈旧族体检**，量两个现实：
> **本机兄弟仓当前版本**（多数仓用 CI-friendly 的 `${revision}`，要去 `<properties>` 里取）
> 与 **中央 `maven-metadata.xml` 的 `<release>` / `<versions>` 最高版**（两个都取 ——
> Central 的 `<latest>` 语义是"最后部署"而非"版本号最大"，只看一个会被它骗）。
> `--write` 时有落后族就退出码 3 并逐条列出，确认接受"有意滞后"才加 `--allow-stale`。
>
> `z-util` 那格值得单说：本机工作区当时还停在 **1.0.18**，是中央先到了 1.0.19。
> 这正是本仓早就写下的那条口径「**落后≠该抬，别照 `<latest>` 盲抬**」的考验 ——
> 最后用 `git ls-remote origin main` + `git show FETCH_HEAD:pom.xml` 实测**远端 main 的
> `<revision>` 就是 1.0.19**（本机落后一个提交）才抬的，**依据在仓里，不在 `<latest>` 上**。
>
> **已加的防呆（四道，2026-10-06 一天之内补齐）**
>
> | 守卫 | 拦的是什么 | 为什么单列一道 |
> |---|---|---|
> | 守卫〇 | `z-boot-fleet:<当版>` 在 repo1 已占用 | 拿已发布版本号重发只会 400，而 400 之前你已经把这份"发不出去"的清单当权威用了一轮 |
> | 守卫〇bis | `z-boot-parent` 的 `<z-boot-fleet.version>` 与 `FLEET_VERSION` 不同格 | parent 会 import 一份没人维护的旧权威 |
> | 守卫〇ter | 22 份 starter 里那句字面 `import z-boot-fleet:<号>` 与 `FLEET_VERSION` 不同格 | 前两道**都不看 starter**，而绝大多数消费者走的正是 starter —— 只抬 `FLEET_VERSION` 就能两道全过、把同一个 bug 原样重演 |
> | 守卫〇quater | 每份 starter 的 `<parent>` 版本 ≠ 它自己的 `<version>` | 同一条不变式（starter 与聚合件同版本）有**三个可观测面**：字面 import、`<parent><version>`、自身 `<version>`。只断第一个，另两个各自漂。漏它的症状极具误导性：relativePath 与 parent 版本不符时 Maven **放弃相对路径、转去仓库解析旧聚合件**，于是表现为"某个依赖 version is missing" —— 与版本同步看不出任何关系 |
>
> 每道都做过**双向**反向验证（故意弄坏 → 必须退出码 3 且逐条列出；恢复一致 → 必须放行）。
> 只验过"会触发"的守卫等于没验 —— 一道恒红的守卫比没有更坏。
>
> ⚠️ **下面这段讲的是已退役的 `gen_fleet_bom.py`**（2026-10-08 火车制重构后由 `gen_train_bom.py` 接替）：
> 现役写手只有 `--write` 一个落盘开关，没有 `--parent` / `--write-parent` / `--allow-drop`。
>
> **`--write-parent` 的静默丢弃当年也已堵上**（历史）：`z-boot-parent` 里自家 starter 那一段是脚本维护的
> （`<!-- BEGIN z-boot-self ... -->`，勿手改），它按"repo1 上取得到就收、取不到就丢"来算。
> 问题是**丢得毫无声响** —— `z-boot-base` 当年就是这样从这段里消失的，至今没回来，
> 于是消费者引用 `z-boot-base` 时没有版本可用（与 `z-boot-jackson-starter` 同一类洞，
> 只是那一格先被踩到了）。现在丢弃会**硬失败退出码 3** 并列出是哪几个，
> 确认接受残缺的 parent 才加 `--allow-drop`。
> ⚠ 由此产生一条**发布顺序约束**：`--write-parent` 要等 `z-boot-starter` /
> `z-boot-integration-starters` 当版落地（ranged GET 见 200）才收得全 ⇒
> **starter 必须先于 parent 发布**。
>
> 顺带修掉 `write_parent` 里一个**量错了对象**的 bug：它原来拿 **parent 自己的版本**去探
> repo1（`exists(a, parent_ver)`），为了自洽又加了一条"parent 自身版本必须 == `<z-boot.version>`"
> 的硬错把两条线绑死。可它们本来就是**两条独立的发版线** —— 实测 parent 已发 1.0.26、
> starter 在 1.0.25（1.0.24/1.0.25 两个 parent 版本当天都被占用了），绑死就意味着 parent
> 永远追不上，或者逼着把没打算发的版本号发出去。
> 现在改成按 `<z-boot.version>` 探，并换上有意义的那条不变式：**盘上每个自家 starter 都确实在
> `<z-boot.version>` 那一格**（否则 parent 钉的是一个没有任何模块在的版本号）。


```bash
# 真源是脚本里的这张表：repo 目录 -> (property 词根（发成 `<词根>.version`）, 版本)，共 25 族
FAMILIES = { "z-cache": ("z-cache", "1.3.6"), "z-llm": ("z-llm", "0.1.7"), ... }

python3 _doc/003_script/gen_fleet_bom.py          # 只算不发：逐 family 打印"收几件 / repo1 是 OK 还是 MISSING"
python3 _doc/003_script/gen_fleet_bom.py --write  # 落成 z-boot-fleet/pom.xml
```

脚本的判据不是"我以为这个版本存在"：每个候选坐标都用 `curl -r 0-0` 打 repo1 的 `.jar`/`.pom`
（⚠ **HEAD 不行**，repo1/Fastly 对 HEAD 不给 200，只有 200/206 算活着），200 才写进 pom；
拉不到就报 `MISSING`，本机有 `~/.m2` 副本报 `PENDING`（已 deploy 未索引）。
**所以 fleet 里不存在"凭记忆钉一个还没发出去的版本"这条路**——1.0.18 之前那 36 行 `${z-*.version}`
是手抄的，抄错没人拦得住。

```xml
<!-- z-boot-fleet/pom.xml（脚本产物，勿手改） -->
<properties>
    <z-cache.version>1.3.6</z-cache.version>
    <z-llm.version>0.1.7</z-llm.version>
    <z-graph.version>1.0.8</z-graph.version>   <!-- 1.0.6 作废（api/protocol 是 52=Java 8、core/bolt/starter 是 61=Java 17，
                                                    class major 实测混装）、Central 不许覆盖 ⇒ 只能抬号；1.0.7 是 Java 8 那一版
                                                    （2026-09-28 发到 repo1 实测 200），1.0.8 是 repo1 现读的最高一致版 -->
    ...                                        <!-- 共 25 格（1.0.1 批次新登记 4 族：z-mist / z-qa / z-camuda / z-indexer） -->
</properties>
```

> 别指望"改 property 一处"就对外生效：property 只影响**下一次构建**，业务方拿到的是
> `z-boot-*-starter` 发布件 pom 里**已经展开成字面量**的版本号。抬完必须发版才对外可见。
> 1.0.19 起"发版"的粒度变小了：兄弟版只需 `publish z-boot-fleet`，但 starter 侧把版本格写死成
> `import z-boot-fleet:<号>`（字面量，22 份 pom 各一份），所以 fleet 重发一版时要连 starter 一起重发
> 才对外可见（1.0.19 那一轮卡在 `1.0.0` 上把 20 个 starter 拖成半发，就是同一件事的反面）。
> 2026-09-26 这条正反两面都量过：`${z-msg.version}` 抬到 1.1.0 之后、1.0.15 发布**之前**，
> repo1 上 1.0.14 的 `z-boot-msg-starter.pom` 里读到的还是 `z-msg-web:1.0.0`；
> 1.0.15 上线后同一处 curl 回读 = **1.1.0**；1.0.16 上线后（21:58 那次 curl）再回读 = **1.2.0**。
> 19/19 个 starter 的发布件都按这条对过账，且那 19 个期望值是**从下面那张表机械解析**的
> （21:5x 对 1.0.16 重跑：19/19 一致、0 不一致，见表格下面那段）。

> **曾经欠着的一格（2026-09-27 登记 → 1.0.19 兑现）**：repo1 已有 z-llm **0.1.6**（#40① 的
> "body 读坏回 400 且不再把 controller 方法签名吐给调用方"），而本仓 `<z-llm.version>` 仍是
> **0.1.5** —— 尺是现成的：`python3 ~/.cache/zboot-1016/latest-census.py` 读
> 「分母 19 个坐标 / **LAG 1**：`z-llm-starter` 仓内 0.1.5，repo1 最新 0.1.6」（同一次运行内的
> 阳性对照：把 z-cache 强行退回 1.3.1 后 LAG=2 ⇒ 这一格不是尺瞎）。
> ✅ **这一格 1.0.19 已兑现**：`z-boot-fleet` 的 `<z-llm.version>` = **0.1.6**（脚本对 repo1 实测过才写进去的）。
> 现值已再往前一格：fleet 1.0.2 钉的是 **0.1.7**（`z-llm-starter-0.1.7.pom` 在 repo1 实测 206；1.0.1/1.0.2 两格这一项同值）。
> 上面那段登记原文保留，因为它记的是"仓内改了、对外没兑现"这件事**只在尺的 F 判红里现形**——
> 1.0.19 的重构就是把这条教训固化成了流程：版本格由脚本从 repo1 回读生成，不再靠人回读声明行。
> `z-opc/z-middleware-integration-test` 原本还自己抄了一份 `<z-llm.version>` **死副本**（本文件内引用次数 0），2026-09-27 已删，
> 删前删后 `dependency:tree` 逐行 diff = 0 行 ⇒ 它从来就没决定过任何读数。
> 在 1.0.19 之前，只有像 z-opc 那样**直接**声明 `z-llm-*` 的消费者能吃到 0.1.6。

消费者的口径没变：`<z-boot.version>` 一处决定所有 z-boot 坐标；第三方锁来自 import
`z-boot-dependencies`，兄弟仓 `z-*` 锁来自 import `z-boot-fleet`（1.0.19 起两者成对，starter 的 pom 里
就把这两条并列 import 写死）。发布件的 pom 里版本全是字面量，`<revision>` 那个占位符从此不出现在
z-boot 自己的 pom 里。

### 自定义 z-boot 内部 starter（私有）

```java
@Configuration
@ConditionalOnClass(MyFeature.class)
@ConditionalOnProperty(prefix = "z.boot.myfeature", name = "enabled", havingValue = "true")
public class MyFeatureAutoConfiguration {

    @Bean
    public MyFeature myFeature(MyFeatureProperties props) {
        return new MyFeature(props);
    }
}
```

参考 `z-boot-ctc-starter`（唯一真有实现的：4 个 class，含 `ZBootCtcProperties` + `ZBootCtcAutoConfiguration`
+ 两个 HTTP hook 默认实现）。其余 `z-boot-*-starter` 的那个 `ZBoot{Pkg}AutoConfiguration` 只是**无注解的空类**
（`public final class` + 私有构造），既不会装配 Bean，也没有配套 Properties——名字里的 `AutoConfiguration`
是历史包袱，别照它抄，也别指望 import 就有效果。

---

## 🧪 集成测试覆盖

> **2026-10-05 起本节描述的测试模块已删除。**
>
> 原先承载这些 IT 的是 `z-opc/z-middleware-integration-test` —— 把 z-boot / z-cache /
> z-mq / z-oss / z-rpc / z-camuda 等十余个中间件的发布件验证集中放在 z-opc 里。位置不对：
> **每个仓该验自己的发布件**，不该集中到别人的仓里跑（还导致它不在任何 reactor 内、得
> `mvn -f` 单独跑、版本号抄在本地副本里长期滞后）。
>
> 现状：各仓在自己仓里、紧邻各自的 `deploy_maven_center.sh` 放一个 `verify_central.sh`，
> 对**真实的 Maven Central** 跑，校验 `.pom` / `.jar` / `-sources.jar` / `-javadoc.jar` /
> `.asc` 签名 / POM metadata（groupId·artifactId·version·name·license·scm·developers）/
> sources.jar 内含指定类。已落地：z-camuda、z-mq、z-cache、z-oss、z-config、z-boot。
>
> ```bash
> cd <仓> && bash _doc/003_script/verify_central.sh
> ```
>
> **三个仓特有、别仓没有的加强（③ 为 2026-10-07 新增）**
>
> ① **按构件解析版本**。z-boot 没有 `<modules>`，每个子目录是独立发版工程、版本线各不相同
>    （根 1.0.19 / dependencies 1.0.20 / fleet 1.0.2 / starter 群 1.0.22）。只解析一次仓级版本
>    套到全部 28 个构件上，会让 27 个验的是过期号 —— 它绿是因为中央上**曾经**有过那些号，
>    不是因为当前源码发上去了。有 `<modules>` 的仓全仓共用一个版本，两种模式等价。
>    收口行会把实际验的版本组合列出来（`各构件用自己 pom 的版本：1.0.19 1.0.2 1.0.20 1.0.22`），
>    免得"全绿"看不出到底验了什么。
>
> ② **第 4 段：发布件内容比对**（清单 `_doc/003_script/verify-content.txt`）。
>    前三段验的都是「这个坐标这个版本能不能拉到」，**拉得到就绿，不看那个 pom 里装的是什么**。
>    于是一整类事故全漏：改了没抬版本、坐标族改名、版本格抬了没发。
>    本段把线上 pom 拉下来与本地源码 pom 做**结构性**比对 ——
>    ① `dependencyManagement` 里受管的 `<artifactId>` 集合 ② `<properties>` 各键的值。
>    它在 z-boot 上当场抓到三件（详见上面「fleet 抬号只做了一半」）：
>    线上 1.0.2 仍管 `z-wf-core`/`z-wf-starter`/`z-wf-web`（已改名的旧坐标）、一个 `z-camuda` 都没有；
>    `<z-kb.version>` 线上 1.0.5 / 本地 1.0.7；`<z-util.version>` 线上 1.0.16 / 本地 1.0.18。
>
> ③ **第 5 段：fleet 内联版本对账**（`_doc/003_script/fleet_inline_check.py`，2026-10-07 新增）。
>    第 ② 段的口径是「同一构件：线上 pom vs 本地源 pom」，比的两样是 `dependencyManagement`
>    受管集合与 `<properties>`。**叶子 starter 两头都没有可比的**——它的源 pom 写 `<dependency>`
>    不写 `<version>`（版本由 import 的 fleet 供），发布件里才由 flatten 把算出的版本**内联成字面量**；
>    于是第 ② 段对 22 件 starter 恒判 SAME，而"fleet 抬号、starter 没重发"这一整类恰好只活在内联值里。
>    本段逐件回读 **repo1 上 starter 发布件**里内联的兄弟版本，与 fleet 源码当前格对账。
>    ⚠ 口径只能是 repo1：本地 `.flattened-pom.xml` 是任何人跑一次 mvn 从同一份源码重算的，
>    与源码天然自洽 ⇒ 拿它对账是恒等式，锁不住任何欠账。
>    现跑读数：**22 件全绿、对账 19 条**（`z-boot-base`/`-web-starter`/`-datasource-starter` 三件
>    不含兄弟仓依赖）；fleet 24 格里被 starter 覆盖 19 格，未覆盖 5 格
>    （`z-agent-kernel` `z-camuda` `z-indexer` `z-mist` `z-util` —— 没有 starter 引它们，本段管不到）。
>    它抓的是真账，不是假想病：拿历史发布件试，`z-boot-gw-starter` 1.0.21/1.0.22/1.0.23 三段线上
>    内联 `z-gw=1.0.5` 而 fleet 已是 1.0.6；`z-boot-script-starter` 同三段内联 `z-script=1.0.1`
>    而格是 1.0.2 —— 这些消费者 pinned 在旧 starter 上就永远带旧兄弟仓，且 Central 不许覆盖，
>    只能抬 starter 版本重发。**闸内置对照**（`--self-test`）：陈旧/缺 `<version>`/`${...}` 占位符
>    三类病灶必须全抓到，一致面值与外部坐标不得误报，计数应比 4 报 3；对账条数为 0 时闸门判红而不是判绿。
>
> 下面保留 2026-09 的历史读数，仅作背景，不再是当前可执行入口。

<details>
<summary>历史：原 z-opc/z-middleware-integration-test 的 IT 清单与读数（2026-09-26）</summary>

该模块 2026-09-26 21:46 本机跑绿：`Tests run: 57, Failures: 0, Errors: 0, Skipped: 20`（12 个类）。
其中两支管 z-boot 对外契约：`ZBootAggregatorStarterMavenCentralPullIT`（4 例，24.47 s）验发布件里
聚合关系对不对、`ZBootBomExternalResolutionIT`（5 例）验外部 import 者能不能解析。

⚠ 整模块 57 例里有 20 例是关着的：6 个类级 `@EnabledIfEnvironmentVariable` 开关
（`RUN_ZCACHE_IT` / `RUN_ZMQ_IT` / `RUN_ZOSS_CENTRAL_IT` / `RUN_ZRPC_CENTRAL_IT` 等）——
**`BUILD SUCCESS` 不等于那些都被验过**，这是它最大的坑。

⚠ 该模块 import 的 BOM 停在 1.0.11（本地副本），而盘上 pom 是 `${z-boot-floor.version}` = 1.0.20，
所以「BOM 对外失效」那个缺陷从来没打到本模块 —— 这也是为什么修完缺陷后只需跟版、不必改判据。

它验的是「发布件里聚合关系对不对」，**不验** jar 里有没有 class、也不验 property 抬的版本有没有
真的进入发布件（那要 `dependency:tree` + 发版）。上面「已发布到 Maven Central」那段的
84 构件字节普查（`~/.cache/zboot-1016/census2.py`）也不在 IT 里，每轮发版手工跑一次。

</details>

---


## 📚 详细文档

- [三层架构与职责边界](https://github.com/z-opc-foundation/z-opc-foundation-lead/blob/main/001_项目认知/002_z系列架构与职责边界.md)
- [L3 中间件聚合 starter 矩阵](https://github.com/z-opc-foundation/z-opc-foundation-lead/blob/main/001_项目认知/002_z系列架构与职责边界.md#l3-中间件聚合-starter-矩阵)
- [踩坑记录 / Maven Central 发布](https://github.com/z-opc-foundation/z-opc-foundation-lead/blob/main/003_辅助能力/踩坑记录/Maven_Central_发布踩坑记录.md)
- [Maven Central 发布实战指南](https://github.com/z-opc-foundation/z-opc-foundation-lead/blob/main/003_辅助能力/maven-central-publish/references/中央仓库发布实战指南.md)

---

## 🤝 贡献

```bash
mvn clean verify -Pcentral   # 编译 + 测试 + 准备发布
bash deploy_maven_center.sh publish   # 发到 Maven Central
```

新加 starter 时（1.0.19 起的拓扑）：
1. 在 `z-boot-integration-starters/` 下建目录
2. 写 `pom.xml`：`<parent>` 指 `z-boot-integration-starters` 且**版本写字面量**（不再有 `${revision}`），
   自己那份 `<version>` 同样写字面量；`<dependencyManagement>` 里并列 import
   `z-boot-dependencies` + `z-boot-fleet`（都写字面版本），依赖 L3 坐标**不写 version**，由 fleet 下发
3. 新 L3 仓的版本格加进 `_doc/003_script/gen_fleet_bom.py` 的 `FAMILIES` 表，`--write` 重算 fleet
   （脚本会先打 repo1 确认那个版本真的活着）+ 在 `z-boot-integration-starters/pom.xml` 加 `<module>`
4. `mvn -o -B package` 验反应堆，再用 `dependency:tree` 从 **stdout** 读实际落到的 L3 版本
   （**不要** `mvn install`：那会把本机 m2 里的 z-boot 覆盖成未发布版本，
   下游/本机后续构建就分叉于已发布构件——这条踩过。⚠ fleet 例外：它必须 `install` 过一次，
   反应堆外的解析才认它，所以本机那份 `~/.m2` 副本发版后要拿 `.sha1` 跟 repo1 对一遍）
5. `bash _doc/003_script/deploy_maven_center.sh publish integration`（parent 未发时脚本自动前置）
6. 发完逐个 curl repo1 回读：`.pom` 200 **且**正文里那条 L3 坐标的版本号是新的
   （starter 的 pom 是 flatten 过的，property 已展开成字面量，光看 200 验不出版本。
   ⚠ repo1 对 HEAD 不给 200，探活要用 `curl -r 0-0`）

> `.scripts/gen_z_boot_starters.py`（工作区脚本，不在本仓 git 里）**已退役**：模板把 parent/自身版本写死成
> `1.0.1`、缺 licenses/developers/scm、还把 L3 版本内联成字面量，且只覆盖 8 个 starter
> （脚本里出现的 `z-boot-*-starter` 名去重后是 9 个，其中 `z-boot-integration-starter` 不是模块名，
> 真落盘过的只有 cache/graph/gw/kb/mq/oss/rpc/vector 八个——对照现在 20 个集成模块就是 8/20）——
> 重跑会把 8 个 starter 的 pom 打回 2026-08 的骨架。脚本里已加 `RETIRED` 守卫（实测 `rc=2`、不写盘）。

---

## 📄 许可证

[MIT License](LICENSE)

---

## 🔗 相关项目

| 项目 | 关系 |
|---|---|
| [z-cache](https://github.com/z-opc-foundation/z-cache) | 被 z-boot-cache-starter 聚合 |
| [z-mq](https://github.com/z-opc-foundation/z-mq) | 被 z-boot-mq-starter 聚合 |
| [z-gw](https://github.com/z-opc-foundation/z-gw) | 被 z-boot-gw-starter 聚合 |
| [z-kb](https://github.com/z-opc-foundation/z-kb) | 被 z-boot-kb-starter 聚合 |
| [z-vector](https://github.com/z-opc-foundation/z-vector) | 被 z-boot-vector-starter 聚合 |
| [z-graph](https://github.com/z-opc-foundation/z-graph) | 被 z-boot-graph-starter 聚合 |
| [z-rpc](https://github.com/z-opc-foundation/z-rpc) | 被 z-boot-rpc-starter 聚合 |
| [z-oss](https://github.com/z-opc-foundation/z-oss) | 被 z-boot-oss-starter 聚合 |

> 这张表只有 8 行，而实际聚合的 L3 有 19 个（另有 z-config / z-ctc / z-llm / z-mcp / z-skill / z-agent /
> z-bot / z-agent-proxy / z-msg / z-schedule / z-script）。没把剩下 11 个的 GitHub 链接补上，是因为这些 URL 我没逐个
> 核实过存在性——宁缺不编。要看全量对照，看上面那张 19 行的表。

---

## 📮 联系

- GitHub Issues: 提交 bug / feature request
- Email: yuku123@users.noreply.github.com

## 模块结构

这一节以前抄了第二份目录树（停在"集成 starter (9 个)"、还带 `本地 16379` 这类没出处的端口），
和上面「🏗️ 项目结构」那份两次抬号都没同步 ⇒ 删掉，只留一份。
完整 23 条 active `<module>`（根 0 + `z-boot-starter` 3 + `z-boot-integration-starters` 20）+ 一个未进反应堆的目录，见上面「🏗️ 项目结构」一节。

## 用法

> ⚠ 这一段是防"版本号腐烂"的制度，不是装饰。2026-09-26 的整批腐烂（README 停在 1.0.2、lead 停在 1.0.9、
> pom 是当时的发布版）成因就是**同一段 XML 被抄了三份、抬版只改了一份**。
> ✅ **三份已收敛成一份真源 = 「🚀 5 分钟接入 · 方式一」**（CEO 2026-09-26 点头"执行这五项修改"之后做的）：
> 真源那份补成超集（多一行 `z-boot-mq-starter`，使被删的两份一个字都没丢），
> 「⚙️ 实用 Case · Case 1」和下面「### 业务方接入」两整块 XML 换成回指真源的链接。
> 实测效果：本文件行数 `4ed124a`=857 →（收敛这一笔）`1e6a5c8`=803 → 工作树现在 822
> （后面这 19 行是 pin 分叉声明加回来的，`git diff --numstat` = `19 0`，纯增行；`1526342`=840 是 1.0.16
> 那批文档收口的读数）——**这三个数各自钉一笔，别拿任何一个当"现状"，现状一律 `wc -l README.md` 现测**；
> 尺的判定分母 25 → **14 行**（收敛后仍围栏内 14 行、值只有一种
> `1.0.16`、STALE 0 ⇒ PASS，同一轮把第 24 行改成 `1.0.9` 的内存副本当场判出 STALE 1 ⇒ 尺有牙）。
> 留一条能跑的账兜底：`~/.cache/zboot-1016/readme-classify.py` —— 它从根 pom 读 `<revision>`
> （剥掉 XML 注释再读，见下方 ⚠），然后要求**代码围栏内每一行 `<version>X</version>` 都等于那个值**，
> 围栏外的提及只列出来不参与判定。
> ⚠ **别拿 `grep -c "<version>1\.0\.16</version>"` 当尺**：这个数本身会随示例增减而漂（今天就是 25 → 14），
> 而且 1.0.15 那轮的 26 里含「5 分钟接入」末尾那句 `<version>1.0.15</version>` 取证叙述——**别按行号去找它，
> 行号会随每次编辑漂**（它这轮就从第 63 行漂到第 68 行）， blanket sed 会把这段**历史测量**改坏
> （1.0.16 这轮就是这么差点丢掉的）。
> ⚠ 这把尺第一次跑判的是"所有示例都没跟上 `X.Y.Z`"——根 pom 第 10 行**注释里**就写着
> `<revision>X.Y.Z</revision>`，不剥注释量到的就是它。
> 对不上就是漏改了某一份——不用眼睛找，一条命令判红。

### 业务方接入 (推荐: 一次性引入 z-boot)

这段以前抄了第三份"完整接入 XML"（和上面「5 分钟接入 · 方式一」逐行同构），2026-09-26 删掉，
只留真源那一份：BOM import + 每个 starter 自带 `<version>`，形状见
[🚀 5 分钟接入](#-5-分钟接入)。要挑哪些 starter 看「z-boot\* 聚合 starter（19 个）」那张表。

### 全世界开发者 (外部, 一行 import 一个中间件)

```xml
<dependency>
    <groupId>io.github.yuku123</groupId>
    <artifactId>z-boot-cache-starter</artifactId>
    <version>1.1.2</version>
</dependency>
```

application.yml:

```yaml
z:
  cache:
    enabled: true
    host: localhost
    port: 6379
```

启动类加 `@SpringBootApplication` 即可——但**"即可"只对默认开的那几个成立**：
`zmq` / `zgw` / `zkb` / `z.rpc` / `z-msg` 是 `matchIfMissing=true`（import 就装配），
而 `z.cache` / `z.graph` / `z.config` / `z.llm` / `z.mcp` / `z.skill` / `z.agent` / `z.boot.ctc` 必须显式写
`enabled: true`。逐行对照见上面「z-boot-* 聚合 starter（19 个）」表的最后一列。

## L3 中间件聚合 starter 矩阵

矩阵只有一份，在上面 **「已发布到 Maven Central 的所有模块 → z-boot-* 聚合 starter（19 个）」** 那一节。
这里以前抄过一份副本（11 行、版本列停在 cache 1.0.2 / graph 1.0.1，还带 `默认端口` 列），
两次抬号都没同步它，所以删掉——第二份表只会制造第二个"看起来对"的数字。

## 历史

- **2026-08**: 从 z-opc monorepo 拆出, 独立为 z-opc-foundation 产品仓
- **2026-07 之前**: z-boot 是 z-opc 子模块 (`z-opc/z-boot/`)

## 与其他仓的关系

```
z-boot (本仓)              ← 版本权威 (BOM)
   ↑
   ├── import BOM 锁版本
   │
z-opc (主后端)              ← 消费者
   └── （已无 `z-opc/z-boot/` 目录；旧注释说"暂时保留 z-config/z-ctc/z-lc/z-mist/z-msg 业务 starter"已作废——
       实测它们各自是 `z-opc-foundation/` 下的同级仓，z-opc 里剩下的 z-* 目录是业务域：
       z-agent / z-asset / z-ext / z-meta / z-opcs-bridge / z-product / z-qa / z-rpa / z-task / z-team / z-tool / z-trade）
```

**z-boot 不依赖任何 z-opc 业务模块**。版本由 z-boot 锁定。

> ⚠ "消费者 import BOM 就拿到全部约束"这句**只对钉字面版本的那批第三方成立**：repo1 的
> `z-boot-dependencies-1.0.15.pom` 里 `io.github.yuku123` 坐标**一共只有 3 条**
> （逐条解析 `<dependencyManagement>` 得到：`z-graph-api` / `z-graph-core` / `z-graph-protocol`，
> 连 `z-graph-spring-boot-starter` 都不在——早先这里写过"四个坐标"，那是把 pom **注释里**
> 解释"为什么不放 starter"的那一行当成了坐标）。**1.0.15 及之前**这三条的版本还是 `${z-graph.version}`
> 占位符、对外部 import 者**一条都落不下来**；**1.0.16 起落得下来**（发布出去的父 pom 带上了
> `<properties>`，实测：只 import 该 BOM 的干净 pom 里无版本声明 `z-graph-api` ⇒ 解析出 1.0.5，
> 且有 `ZBootBomExternalResolutionIT` 常驻钉住），机制与取证见上面「第三方版本权威（BOM）」。
> 其余 z-* 版本钉在 `z-boot-integration-starters` 的 `<dependencyManagement>` 里，
> 只有走 `z-boot-*-starter` 聚合的消费者才继承得到。直接在 pom 里写 `io.github.yuku123:z-cache-*`
> 而不引聚合 starter 的模块，BOM 不会给它任何版本约束。

## 发布

一键脚本在仓内：`_doc/003_script/deploy_maven_center.sh`（凭证读 `.env`，密钥环 `./.gnupg`，两者都被 `.gitignore` 排除）。

```bash
./_doc/003_script/deploy_maven_center.sh readme                # 摘要：前置 + 文件夹语义 + 判据
./_doc/003_script/deploy_maven_center.sh publish --dry fleet    # 只 mvn verify：编译+sources+javadoc+gpg 签名，不打包不上传
./_doc/003_script/deploy_maven_center.sh publish --bundle fleet # bundle 演练：连打包都跑，只把上传目标指到不可达域名
./_doc/003_script/deploy_maven_center.sh bundle <folder>/target/central-publishing/central-bundle.zip  # 逐坐标点件
python3 _doc/003_script/central_pom_scan.py                # 上传前静态点伤，一次扫 ../ 下所有带 central profile 的仓
./_doc/003_script/deploy_maven_center.sh publish fleet          # 只发一个文件夹（脚本会在当版 root 未上线时自动前置）
./_doc/003_script/deploy_maven_center.sh publish                # 按序全发 root→deps→fleet→parent→starter→integration
```

1.0.19 起**发布粒度 = 文件夹**：脚本按 `FLEET_ORDER` 逐文件夹 `mvn -f <folder>/pom.xml deploy -Pcentral`，
每个文件夹先回读 repo1，**同版本已上线就跳过**（Central 不允许覆盖，硬重发只会 400）；如果你只发子文件夹
而当版 parent 还没上线，脚本自动把 parent 前置。日志 `/tmp/z-boot-deploy-<folder>.log`。

`--dry` 到 verify 为止，**看不出 bundle 里到底装了什么**：pom-only 模块少件、`*-admin` 这类"永不发布"的模块
混进包里，都只在打包那步现形 —— 所以有 `--bundle`：staging/签名/打包全按发布态真跑，只把 `centralBaseUrl`
指到解析不了的域名，于是一件都发不出去，但包内容可以逐坐标点清楚。`--bundle` 现在自带点件
（`bundle_audit`：每个坐标要 `pom + jar + -sources.jar + -javadoc.jar` 四件齐、各自带 `.asc`，pom-packaging
只要 pom），缺任意一件直接 `rc=1`；拿到别人的包也能点，用 `bundle <zip>` 子命令。动过 flatten 配置、
`excludeArtifacts` 或新加文件夹时先走一遍它（2026-09-28 就是这么验掉 z-ctc 的 `z-ctc-admin` 排除生效的：
102 个文件里 admin 命中 0；integration 演练 21 个坐标 0 缺件）。

⚠ **`maven.deploy.skip` 拦不住 Central** —— `central-publishing-maven-plugin` 不认这个属性，实测照样把
admin 的 pom/jar/exec fat jar 全打进 bundle。要挡只能用插件自己的 `excludeArtifacts`（按 artifactId 精确匹配）。

`central_pom_scan.py` 是上面两类事故的**上传前**版本：静态扫 `../` 下每个带 `central profile` 的仓，报四类
—— B `deploy.skip=true` 却没进 `excludeArtifacts`、C 发布的 pom 缺自己的 `<name>`、D `dependencyManagement`
条目无 `version`、E 插件无 `version` 且父链无兜底。它按 Maven 口径解析 `<modules>`（注释掉的 module 不算，
`z-config-admin` / `z-oss/_frontend` / `z-gw-examples` 这些"目录在、reactor 不在"的不会误报），根 pom 无
`<modules>` 的 z-boot 文件夹拓扑单独认。实测口径：25 仓 / 0 缺陷；正负双向都验过（造一个缺 javadoc.jar
和一个 `.asc` 的包，两处缺口都报出且 `rc=1`）。

抬一格兄弟仓 L3 版本的完整动作只有三条命令：`gen_fleet_bom.py --write` → `publish --dry fleet` → `publish fleet`。
以前这件事要重发整个 z-boot（27 个坐标），因为版本格住在根 pom 的 `<properties>`、经
`z-boot-integration-starters` 的 36 行 `<dependencyManagement>` 下发。
`--write` 现在带守卫：只要有格在 repo1 上还取不到（PENDING），就拒绝落盘并 exit 2 —— 把不存在的版本钉进
BOM 是"烧格子"，Central 不许覆盖，只能靠抬版本号重发来收拾（`--allow-pending` 才放行）。

**上传成功 ≠ 收下**：`Uploaded bundle successfully … will publish automatically` 之后 Central 还要异步校验整批
组件，任何一个 pom 不合格整批 FAILED，而 mvn 侧早就 BUILD SUCCESS 了（z-ctc 1.0.2 就是这么挂了 2.5 小时：
repo1 一直 404，实际 17:36 那批已判 FAILED，错误只有一行 `Project name is missing` 挂在 `z-ctc-admin` 上）。
查法：

```bash
curl -u "$CENTRAL_USERNAME:$CENTRAL_TOKEN" \
  'https://central.sonatype.com/api/v1/publisher/deployments?page=1&size=5'
# 逐件看 deploymentState / deploymentComponents[].errors
```

这份清单有一小时量级的滞后（刚发的那几条不在里面），`/publisher/status?key=` 实测一律返 500，别指望它。
最终判据还是 repo1 回读。

（以前这里写的 `lead/003_辅助能力/maven-central-publish` skill 和 `z-util/发布指引.md` 都不是仓内可依赖的入口：
后者 `find` 零命中，前者是另一台机器的文档。发布手册从此以本脚本 + 本节为准。）


## 文档目录

本仓文档收口在 `_doc/` 下（`find _doc -mindepth 1 -type f` 现测：29 个文件 —— `001_arch/` 2 个 + `003_script/` 27 个；
`002_deploy/` 与 `004_skill/` **槽位不建**（`002_项目文档收口规范` 2026-09-30 版：桶按需建，未用不建目录）——
本仓是版本权威 + starter 聚合层，不启进程、没有 Dockerfile / compose / k8s，所以部署与 skill 槽位是空的）。

- [`_doc/001_arch/`](_doc/001_arch/) — 架构与协作约定：
  - [`00-overview.md`](_doc/001_arch/00-overview.md) — 项目总览：火车制拓扑、三个 pom 聚合层与 19 个集成 starter 的真实形态、
    `z-boot-parent` 256 条 dependencyManagement 的三段构成、发布判据脚本分工、源码包树
  - [`AGENTS.md`](_doc/001_arch/AGENTS.md) — AI 协作入口：两层版本权威（地板 / fleet）+ `z-boot-parent`
    消费入口的分工、新增 starter 步骤、抬版本三条路径、"不要做的事"（勿手改 fleet pom、勿在根 pom 放第三方 DM、
    flatten 模式为何不能是 `oss`）、发布口径。⚠ 它开头那两个受管项读数（156 / 163）已过期，现值以下面
    README「BOM」一节为准：**地板 155 条 / fleet 193 条**。

- [`_doc/003_script/`](_doc/003_script/) — 发布与量具（本仓的"可执行判据"都在这里，共 27 个文件）：
  - [`doc_audit.py`](_doc/003_script/doc_audit.py) — 全组织文档收口闸门：扫 35 个 z-* 仓的仓根散件（R1）、
    `_doc/` 根散件（R2）、非编号表目录（R3）、空桶（R4）、README 断链（R5）、脚本仓根定位（R6）、
    运行态件与 `.cache` 忽略（R7）。`python3 _doc/003_script/doc_audit.py` 有违规则退出 1；
    `--against <ref>` 拿历史树喂它（新判据上线前必须先证明它会红）。依据是
    [`002_项目文档收口规范`](https://github.com/z-opc-foundation/z-opc-foundation-lead/blob/main/008_组织规范/002_项目文档收口规范.md)。
  - [`depth_check.py`](_doc/003_script/depth_check.py) — R6 的补尺：查**按目录深度上溯仓根**的写法
    （`ZBOT = os.path.join(HERE, os.pardir, …)`、`cd "$SCRIPT_DIR/../.."`）与源码/配置里悬空的
    `_doc/...` 字面量。搬桶改的是"层数"，这类断链 R6 看不见（2026-09-30 靠它查出 z-bot 48 个驱动）。
    `python3 _doc/003_script/depth_check.py [仓名…]`，跨仓引用与临时树形状自动跳过，确要留旧写法行尾加 `DC:ignore`。
  - [`deploy_maven_center.sh`](_doc/003_script/deploy_maven_center.sh) — 一键发布主尺：`publish [folder...]`
    按文件夹发（短名 root / deps / fleet / parent / starter / integration，当版 parent 未上线时自动前置）、
    `--dry` 只到 verify、`--bundle` 打包照打但掐死上传、`bundle <zip>` 逐坐标点四件齐、`gpg-init`、`readme` 摘要
  - [`gen_train_bom.py`](_doc/003_script/gen_train_bom.py) — 火车制拓扑的唯一写手（2026-10-08 重构，接手已退役的
    `gen_fleet_bom.py` 的产物面）：坐标清单从兄弟仓盘上 pom 现取，接入面按「被跨仓真实声明」机械现算，
    版本逐件 HEAD repo1 复核 —— **写盘前**探不到就直接退出码 2 拒绝落盘（防"烧格子"）。
    落盘面 = `z-boot-parent/pom.xml` + 全部 starter pom + 2 个聚合器 pom；
    唯一开关是 `--write`（不带即只算不写）。**旧脚本的 `--parent` / `--write-parent` / `--allow-drop` 已随退役不存在。**
  - [`repo1_census.py`](_doc/003_script/repo1_census.py) — 数一个仓在 Central 上到底发成功没有：坐标机械取自
    磁盘 pom 的 active `<module>`，逐坐标点 pom/jar/sources/javadoc 4 件套（+ `.asc`）；只认 repo1、不回退 `~/.m2`；
    `--repo ../z-xxx` 可点任意仓
  - [`central_chain_probe.py`](_doc/003_script/central_chain_probe.py) — 查"206 但其实读不动"那一族：发布件的
    `<parent>` 链在 repo1 上取不到（如早期写着 `com.zifang:z-opc:1.0.0-SNAPSHOT`）⇒ 干净机器必挂；也查指定仓
    自家 pom 里写死字面版本的 `io.github.yuku123` 依赖
  - [`published_graph_audit.py`](_doc/003_script/published_graph_audit.py) — 逐边对账：自家发布件的 pom 里写着的
    内部依赖坐标，在中央取不取得动（chain_probe 查 parent 链、census 查坐标在不在，这一把查"兄弟依赖边"）
  - [`central_pom_scan.py`](_doc/003_script/central_pom_scan.py) — 上传前静态点伤：按 Maven 口径递归解析 `<modules>`
    出 reactor，报 B（`deploy.skip=true` 却没进 `excludeArtifacts`）/ C（发布的 pom 缺 `<name>`）/ D（DM 条目无
    `version`）/ E（插件无 `version` 且父链无兜底）；认 z-boot 这种"根无 `<modules>`、五个文件夹各自独立"的拓扑
  - [`publish_bump_check.py`](_doc/003_script/publish_bump_check.py) — 判"这一版号还能不能发"：拿盘上
    `.flattened-pom.xml` 与中央同号那份全文 pom 逐坐标比依赖/DM，报 `NEW / SAME / BUMP / SHAPE`，
    `BUMP` = 号已被不可覆盖性锁死、必须抬号
  - [`phantom_dep_census.py`](_doc/003_script/phantom_dep_census.py) — 数"只存在于本机 `~/.m2` 的跨仓
    `com.zifang` 依赖"并分桶（中央没有、本机却有 ⇒ 换台机器当场红）；先剥 XML 注释再数，否则会把记录幻影的
    说明文字数成依赖
  - [`parent_preflight.py`](_doc/003_script/parent_preflight.py) — 某仓迁入 `z-boot-parent` 之前量清它现在
    "靠旧 parent 借到什么"：悬空属性 / 与地板-fleet 面值同或异的版本键 / 自家 reactor 模块清单
  - [`central_deployment_status.py`](_doc/003_script/central_deployment_status.py) — 只读 Central 的
    `/api/v1/publisher/deployments` 状态与失败原因，不打印任何凭证（`/status` 端点实测恒 500）
  - [`secret_gate.py`](_doc/003_script/secret_gate.py) — 推之前扫本次 diff 的机密：只印吃进行数与命中计数，
    绝不打印命中行；退出码 1 ⇒ 人工看过之前不推
  - [`mvn_gate.sh`](_doc/003_script/mvn_gate.sh) — 目录锁保证"同一时刻只有一遍带测试的 mvn"（组织里有写死端口的
    测试：6334 / 6379 / 8888 / 20880…，并行跑会互相踩且报一模一样的错）；只排队不 kill 别人
  - [`repo1-settings.xml`](_doc/003_script/repo1-settings.xml) — 净室复跑用的 settings：必须用 `mvn -s`（不是 `-gs`）
    调用，让 `~/.m2/settings.xml` 整个不生效（aliyun 镜像与那个会缓存 404 的滞后镜像都不再注入），
    配 `-Dmaven.repo.local=<空目录>` 测的就是"换台机器还构不构建得动"
  - [`bump_version.py`](_doc/003_script/bump_version.py) — 抬一仓自身版本：只重写"自己的版本"那三条路径
    （根 `<version>` / 子模块 `<parent><version>` / `<revision>` 属性），不碰别人的 `<version>`
  - [`batch_fix_zboot_meta.py`](_doc/003_script/batch_fix_zboot_meta.py) — 一次性历史工具：批量给 z-boot 各
    starter 补 4 项 pom 元数据 + 占位类（1.0.16 那轮的补件前置，日常发版不需要它）
  - [`install-settings.sh`](_doc/003_script/install-settings.sh) — 把 Central 凭证以 `${env.CENTRAL_USERNAME}` /
    `${env.CENTRAL_TOKEN}` **占位**形式写进 `~/.m2/settings.xml` 的 `<server id="central">`（已存在则备份后注入，
    不落明文口令）
  - [`tierA_parent21.py`](_doc/003_script/tierA_parent21.py) — 消费者轮工具：33 仓 `<parent>` 抬到
    `z-boot-parent:1.2.4`，并撤掉三处过渡性 simpleclient 压法；两阶段（先在内存算完、逐文件硬点命中数，
    不符即退出 2 零写入）
  - [`tierA_comments.py`](_doc/003_script/tierA_comments.py) — 同一轮的第二刀：删格之后把仍会误导人的解释注释
    一并改口（纯历史账保留，只改"现在不再成立"的结论）
  - [`tierA_matrix.sh`](_doc/003_script/tierA_matrix.sh) — 同一轮的逐仓构建矩阵：`clean package -DskipTests`
    串行跑（每仓一次 mvn_gate 取锁），远端只认 repo1

各文档详细说明见文件自身头部注释；仓内所有量具的"为什么存在"都对应一次真实踩坑，别当装饰删。

---

<!-- z-opc-foundation-sibling-registry:v1 -->
<!-- z-opc-foundation-sibling-registry:v1 -->
## 🔗 兄弟仓全景（z-opc-foundation 组织）

本仓隶属于 [z-opc-foundation](https://github.com/orgs/z-opc-foundation/repositories) 组织——一人公司基座的全部自研件（现存 93 仓，含私有仓；口径 2026-12-30 实读 lead 兄弟仓清单）。
> 产品成线后迁出本组织的仓（z-biz-erp / z-biz-rpa 迁入 [z-biz](https://github.com/orgs/z-biz) 组织）不在本清单内；已退役仓（z-agent-proxy / z-kb / z-ontology）迁至 [z-trash](https://github.com/z-trash) 组织 archived 只读。总清单权威持有处在 [z-opc-foundation-lead](https://github.com/z-opc-foundation/z-opc-foundation-lead) `008_组织规范/005_兄弟仓清单.md`。

| 仓 | 一句话说明 |
|---|---|
| [z-agent](https://github.com/z-opc-foundation/z-agent) | 云端 Agent 平台的库与 starter——ReAct/Plan 实现 + 注册中心 + REST 网关 + 只读控制面 |
| [z-agent-kernel](https://github.com/z-opc-foundation/z-agent-kernel) | Agent 框架基座——消息/工具/记忆/provider/会话 SPI + 轻量默认实现（纯 POJO 无 Spring） |
| [z-arthas](https://github.com/z-opc-foundation/z-arthas) | 纯 z-util 生态的 Java 在线诊断工具（对标 Arthas；原名 arthas，2026-12-24 正名）——attach 运行中 JVM，watch/trace/stack/monitor/tt/jad/dump/redefine/mc/ext；1.5.0 纯反射接入 z-jvm guest VM |
| [z-asset](https://github.com/z-opc-foundation/z-asset) | 企业资产台账——实物设备全生命周期 + 域名/证书/许可到期提醒 |
| [z-beat](https://github.com/z-opc-foundation/z-beat) | 轻量服务端日志采集代理（Z-BEAT）——按 z-observer 帧协议采集上报，配 z-observer / z-olap 消费 |
| [z-biz](https://github.com/z-opc-foundation/z-biz) | 商务外壳域——客户/合同/票据/对账四聚合 |
| [z-boot](https://github.com/z-opc-foundation/z-boot) | Spring Boot Starter 聚合仓 + 版本权威（火车制）——唯一消费入口 z-boot-parent **（本仓）** |
| [z-bot](https://github.com/z-opc-foundation/z-bot) | 本地 agent 应用——终端 CLI + HTTP/SSE web 控制台 + 多通道 gateway（飞书/钉钉/webhook） |
| [z-cache](https://github.com/z-opc-foundation/z-cache) | RESP2 协议兼容的分布式内存缓存——Java 8 + Netty，Redis 客户端零修改直连 |
| [z-camuda](https://github.com/z-opc-foundation/z-camuda) | 【已退役·归档】基于 Camunda 的工作流封装层（原 z-wf 改名，与现行 z-wf 无共同历史） |
| [z-chaos](https://github.com/z-opc-foundation/z-chaos) | 纯 z-util 生态的 Java 混沌工程/故障注入工具（对标 ChaosBlade 的 JVM 方法级注入面）——attach 运行中 JVM，不改代码不重启，对指定类/方法注入延迟/异常/返回空值/比例抽样故障，destroy/reset 秒级回滚字节码 |
| [z-cognition](https://github.com/z-opc-foundation/z-cognition) | 业务认知域/认知舱——术语/概念/证据链 + memory/kb/ontology 渐进式模块 |
| [z-community](https://github.com/z-opc-foundation/z-community) | 社区线——技术社区/学习专栏/市场资源（自 z-team-org-community 独立成仓） |
| [z-config](https://github.com/z-opc-foundation/z-config) | 分布式配置中心 + 服务注册中心（类 Nacos）——Netty 长连接推送 + React 控制台 |
| [z-coord](https://github.com/z-opc-foundation/z-coord) | 分布式协调基础层（Raft 共识 + MVCC KV + Lease + Watch + Txn + 选主/锁/服务注册 recipe）——对标 etcd/ZooKeeper 内核，z-opcs/z-rpc 已依赖 |
| [z-crm](https://github.com/z-opc-foundation/z-crm) | 客户关系管理（CRM）——客户/联系人/商机/跟进/线索/合同/回款/任务/工单 9 表 + 总览统计，一个依赖拿到全套 `/api/crm/**` 与 `/z-crm/*` 前端面 |
| [z-ctc](https://github.com/z-opc-foundation/z-ctc) | 4A 中心——认证/授权/账户/审计，多租户 JWT + SSO 跨子域 |
| [z-db](https://github.com/z-opc-foundation/z-db) | 自研 Java 17 嵌入式关系型数据库——SQL/索引/事务/WAL+快照持久化 + JDBC 驱动 |
| [z-depot](https://github.com/z-opc-foundation/z-depot) | 自研制品仓库——Maven/npm/OCI 镜像与通用制品托管，替代外部 Nexus（2026-12-30 建仓并推送骨架） |
| [z-dms](https://github.com/z-opc-foundation/z-dms) | 数据源管控底座——统一登记、统一建池、统一探活、变更统一推送 |
| [z-docdb](https://github.com/z-opc-foundation/z-docdb) | 轻量嵌入式文档数据库（JSON 文档 + 过滤器 + 更新算子 + 二级索引 + 聚合）——存储引擎复用 z-util-kv，零第三方运行时依赖 |
| [z-env](https://github.com/z-opc-foundation/z-env) | 本地中间件与基础设施环境——31 个 docker-compose 场景 + make 一键运维 |
| [z-erp](https://github.com/z-opc-foundation/z-erp) | 进销存（ERP）全栈独立仓——物料/供应商/仓库/库存/采购/销售/退货/调拨/盘点 17 表 + 总览，出入库校验库存走事务回滚（⚠ 2026-11-18 旧 z-erp 迁入 z-biz 更名 z-biz-erp；本仓为 2026-12-19 同名重建新仓，与旧仓无共同历史） |
| [z-etl](https://github.com/z-opc-foundation/z-etl) | ETL 引擎——DataX 式线性作业 + Flink 式 DAG 流管道（键控状态/水位/窗口） |
| [z-ext](https://github.com/z-opc-foundation/z-ext) | Java 扩展点框架——@ExtPoint/@ExtImpl 运行期选实现，五档侵入方式 |
| [z-fms](https://github.com/z-opc-foundation/z-fms) | 新制造财务管理系统（FMS）——总账/凭证/科目/账簿/结账/应收应付/往来/资金/费用/成本/固定资产/工资/预算/发票税务/报表/分析/驾驶舱 16 域 + z-meta 元数据仓，`/api/fms/**` 与 `/z-fms/*` |
| [z-frontend-chart](https://github.com/z-opc-foundation/z-frontend-chart) | 平台共享图表包 @yuku123/z-frontend-chart——自研零依赖 Canvas 2D 引擎（16 类图型）+ ECharts 适配层 + ChartOption 契约（2026-12-19 自 z-frontend-render 隔离；0.3.0 图型大扩展） |
| [z-frontend-common](https://github.com/z-opc-foundation/z-frontend-common) | 全仓共享前端基座——AppLayout/LoginPage 等前端规范的唯一承载 |
| [z-frontend-markdown](https://github.com/z-opc-foundation/z-frontend-markdown) | Markdown 通用共享组件包（npm）——MarkdownLiveEditor/NoteMarkdown/MermaidBlock 单一真源 |
| [z-frontend-render](https://github.com/z-opc-foundation/z-frontend-render) | 平台共享前端渲染引擎——后端 schema 是唯一事实源，报表与低代码共用 |
| [z-graph](https://github.com/z-opc-foundation/z-graph) | 独立图数据库——MVCC 版本链存储 + OpenCypher 子集 + Bolt 风格协议 + React 控制台 |
| [z-gw](https://github.com/z-opc-foundation/z-gw) | 自研高性能 API 网关——Netty 手写运行时，Route/Predicate/Filter 模型可嵌 Spring Boot |
| [z-indexer](https://github.com/z-opc-foundation/z-indexer) | 【已抛弃·不克隆】代码索引服务——仓库注册表 + 定时重建索引 + 符号/调用链查询（CEO 2026-12-16 口径已抛弃，能力归 z-cognition 承接） |
| [z-introduce](https://github.com/z-opc-foundation/z-introduce) | 组织仓库展示站——全仓实测元数据汇总成可搜索静态站点 |
| [z-jvm](https://github.com/z-opc-foundation/z-jvm) | 用 Java 写的迷你 JVM——自研类加载 + 字节码解释器 + 宿主互操作；1.1.0 带 guest 诊断桥（可被 z-arthas attach 观测与热替换） |
| [z-kv](https://github.com/z-opc-foundation/z-kv) | 自研 Java 17 嵌入式有序 KV 引擎——LSM-Tree/WAL/SSTable/Bloom 过滤/快照/写批/分级压缩，零第三方运行时依赖（2026-12-30 建仓并推送；此前本地无 .git） |
| [z-laya](https://github.com/z-opc-foundation/z-laya) | 本地决策模型服务与语料/训练管理台——Jev 兼容的结构化判定（choice/score/noul 带概率），自养语料与模型（2026-12-30 建仓并推送；此前本地无 .git） |
| [z-lc](https://github.com/z-opc-foundation/z-lc) | 低代码平台——DB 驱动通用 CRUD 引擎 + 报表/模型设计框架 |
| [z-llm-agent](https://github.com/z-opc-foundation/z-llm-agent) | CLI Agent 服务化——把本机 CLI agent（CC/Hermes/Qoder 等）暴露成 OpenAI 兼容对话 API |
| [z-llm-gateway](https://github.com/z-opc-foundation/z-llm-gateway) | LLM 网关——OpenAI/Anthropic 双协议面 + 多 vendor 凭据池、限流与 token 记账 |
| [z-llm-msghub](https://github.com/z-opc-foundation/z-llm-msghub) | msgHub 中心消息路由——WebSocket 中心枢纽 + Agent 侧客户端 SDK |
| [z-mcp](https://github.com/z-opc-foundation/z-mcp) | MCP 服务端 + 上游聚合网关——Java 8 手写协议层，Spring Boot 自动装配 |
| [z-meta](https://github.com/z-opc-foundation/z-meta) | 元数据管理平台——租户/应用/接口清单登记 + @BizModel 业务模型采集 |
| [z-mill](https://github.com/z-opc-foundation/z-mill) | 资料磨坊——全格式文档转 Markdown/JSON/纯文本/HTML（对标 MinerU） |
| [z-mist](https://github.com/z-opc-foundation/z-mist) | KMS 分布式密钥/秘密管理平台——集中加密存储 + Netty 协议 + starter 嵌入 |
| [z-mq](https://github.com/z-opc-foundation/z-mq) | 自研分布式消息队列——NameServer+Broker+Store，形状对标 RocketMQ、自有 Netty 协议 |
| [z-msg](https://github.com/z-opc-foundation/z-msg) | 多通道消息 + WebSocket 实时下发基础设施——短信/邮件/站内信/Webhook/IM 平台 |
| [z-observer](https://github.com/z-opc-foundation/z-observer) | 可观测性域——指标/日志/链路 + 告警引擎 |
| [z-olap](https://github.com/z-opc-foundation/z-olap) | 自研 Java 17 嵌入式列式分析与日志数仓——时间分区/WAL/列式压缩段 + SQL 分析查询 + 保留与压缩 |
| [z-opc](https://github.com/z-opc-foundation/z-opc) | 一人公司统一后端+统一前端——单 JVM all-in-one 承载协作/Agent/RPA/交易/资产等业务域与自研中间件 |
| [z-opc-foundation-lead](https://github.com/z-opc-foundation/z-opc-foundation-lead) | 组织治理大脑——事实表、强制规范、跨仓工具集、新机器恢复钥匙（本清单权威持有处） |
| [z-opcs](https://github.com/z-opc-foundation/z-opcs) | 任务撮合/服务市场——用户付费发布诉求，持有者接单完成，金额自动瓜分 |
| [z-ops](https://github.com/z-opc-foundation/z-ops) | 个人公司运维平台——部署单元/镜像构建/WebShell/K8s 巡检 + Ops Agent 执行器 |
| [z-oss](https://github.com/z-opc-foundation/z-oss) | 对象存储服务——自持 local 后端 + aliyun/s3 对接层，starter 注入 OssTemplate |
| [z-product](https://github.com/z-opc-foundation/z-product) | 产品设计信息汇总仓（开发域 PM 工件） |
| [z-qa](https://github.com/z-opc-foundation/z-qa) | 步骤式 API 链路测试平台——用例/计划/执行/报告/质量看板（对标 TestRail·MeterSphere） |
| [z-rpc](https://github.com/z-opc-foundation/z-rpc) | Java 8 + Netty RPC 框架——微内核 + SPI 插件化，形状参照 Dubbo/gRPC |
| [z-rtc](https://github.com/z-opc-foundation/z-rtc) | 生产级实时音视频基础层（WebRTC 信令 + SDP/ICE 协商 + SFU 房间转发 + 媒体轨道模型）——对标 LiveKit/Janus 传输面，JDK 17 + Netty，与 z-voice-demo（ASR/TTS 对话）分工不重叠 |
| [z-schedule](https://github.com/z-opc-foundation/z-schedule) | 分布式任务调度中枢（对标 XXL-Job）——选主 + 时间环排期，starter 嵌入宿主 |
| [z-script](https://github.com/z-opc-foundation/z-script) | 多 DSL 脚本平台 + Mock 平台——沙箱执行/版本灰度/可注册 MCP Tool，starter 内嵌 |
| [z-search](https://github.com/z-opc-foundation/z-search) | 自研 Java 17 全文检索与分析引擎——ES 风格 REST API + 控制台 |
| [z-security](https://github.com/z-opc-foundation/z-security) | 安全线缝合层（原名 z-biz-security，2026-12-15 正名）——场景化策略注册 + 四段流水线缝合与拦截判定 |
| [z-security-audit](https://github.com/z-opc-foundation/z-security-audit) | 审计与合规留痕（数据安全线留痕段）——事件模型 + 哈希链 + 事件出口 SPI + 留存期策略（原 z-audit，2026-12-21 核实 org 内已更名） |
| [z-security-baseline](https://github.com/z-opc-foundation/z-security-baseline) | 终端基线合规引擎（终端安全线预防面）——规则库 + 只读探针 + 判定 + 评分 + 报告 + CLI |
| [z-security-cloud](https://github.com/z-opc-foundation/z-security-cloud) | 云安全态势与权限治理工作台（安全线云原生面）——CSPM 配置检查 + CIEM 权限治理 + 暴露路径 |
| [z-security-compliance](https://github.com/z-opc-foundation/z-security-compliance) | 安全合规与治理工作台（安全线编排系统）——等保2.0/ISO27001 控制项 → 跨仓证据 → 四态评估 + 差距分析 |
| [z-security-detect](https://github.com/z-opc-foundation/z-security-detect) | 端点检测引擎（终端安全线判别面）——规则库 + 条件求值 + 窗口阈值 + 告警抑制 |
| [z-security-forensics](https://github.com/z-opc-foundation/z-security-forensics) | 终端取证引擎（终端安全线复盘面）——证据链 + 时间线 + 可核验取证包 |
| [z-security-llm](https://github.com/z-opc-foundation/z-security-llm) | LLM 应用安全守卫与评测工作台（安全线 AI 攻击面）——四点位护栏 + 工具分级策略 + 红队评测 |
| [z-security-mask](https://github.com/z-opc-foundation/z-security-mask) | 脱敏与遮蔽引擎（数据安全线脱敏段）——按敏感命中位置遮蔽，策略即数据（原 z-mask，2026-12-21 核实已更名） |
| [z-security-network](https://github.com/z-opc-foundation/z-security-network) | 网络安全策略审计台（安全线网络面）——规则表审计 + 遮蔽/冗余 + 推断暴露面 + 分段合规 |
| [z-security-redteam](https://github.com/z-opc-foundation/z-security-redteam) | 紫队与检测覆盖度工作台（安全线红队侧）——威胁画像 + 假设 + 覆盖度 + 检测工程待办 |
| [z-security-response](https://github.com/z-opc-foundation/z-security-response) | 响应处置引擎（终端安全线动手面）——剧本 + 审批闸 + 执行器 + 回滚 |
| [z-security-secret](https://github.com/z-opc-foundation/z-security-secret) | 凭据泄露检测台（安全线 secret 扫描面）——规则 + 掩码指纹 + 白名单 + 准入闸（不存原文不验活） |
| [z-security-sense](https://github.com/z-opc-foundation/z-security-sense) | 敏感识别与分类分级引擎（数据安全线底座）——规则目录 + 可插拔识别器 + 分类分级（原 z-sense，2026-12-21 核实已更名） |
| [z-security-supplychain](https://github.com/z-opc-foundation/z-security-supplychain) | 软件供应链安全与准入工作台（安全线供应链面）——SBOM + 依赖漏洞 + 许可证 + 制品验签 + 准入闸 |
| [z-security-telemetry](https://github.com/z-opc-foundation/z-security-telemetry) | 终端采集与遥测引擎（终端安全线事实来源）——事件模型 + 5 类探测器 + 编排 + 去重 + NDJSON 导出 |
| [z-security-threatintel](https://github.com/z-opc-foundation/z-security-threatintel) | 威胁情报与狩猎工作台（终端安全线情报面）——IOC 库 + 导入校验 + 指标比对 + 狩猎 |
| [z-security-threatmodel](https://github.com/z-opc-foundation/z-security-threatmodel) | 威胁建模与风险评估工作台（安全线设计期）——DFD + STRIDE + 攻击树 + DREAD + 覆盖矩阵 |
| [z-security-vuln](https://github.com/z-opc-foundation/z-security-vuln) | 脆弱性管理工作台（安全线处置闭环）——漏洞/资产目录 + 状态机 + SLA + 例外到期 + 逾期复测 |
| [z-security-watermark](https://github.com/z-opc-foundation/z-security-watermark) | 水印引擎（数据安全线水印段）——显式文字/图片隐写/盲水印，三种技术成对「打+验」（原 z-watermark，2026-12-21 核实已更名） |
| [z-skill](https://github.com/z-opc-foundation/z-skill) | Skill 平台聚合器——归一化各家 Skill 形状，再按各家 API 形状发回 |
| [z-surl](https://github.com/z-opc-foundation/z-surl) | 短网址服务——短码生成/解析/命中统计，starter 一行集成 |
| [z-task](https://github.com/z-opc-foundation/z-task) | 任务协作平台——项目空间/看板/任务卡片（看板范式，对标 Trello·Teambition） |
| [z-team](https://github.com/z-opc-foundation/z-team) | 数字员工协同域——全栈独立仓，自 z-opc 毕业 |
| [z-trade](https://github.com/z-opc-foundation/z-trade) | 交易域独立仓——自 z-opc reactor 迁出 |
| [z-training](https://github.com/z-opc-foundation/z-training) | 培训线——课程/路径/考试/素材/视频/积分（自 z-team-org-learning 独立成仓并更名 training） |
| [z-tsdb](https://github.com/z-opc-foundation/z-tsdb) | 自研 Java 17 嵌入式时序数据库——标签索引/时间分区/WAL/列式压缩段 + 降采样聚合 |
| [z-util](https://github.com/z-opc-foundation/z-util) | 底层 Java 工具库——89 个模块 POM，Java 8/17 口径，按需引用按需升级 |
| [z-vector](https://github.com/z-opc-foundation/z-vector) | 自研 Java 向量数据库——嵌入式+可独立部署，ANN+Payload 过滤，兼容 Qdrant REST |
| [z-voice-demo](https://github.com/z-opc-foundation/z-voice-demo) | 语音链路 demo——流式识别→kernel LLM→流式 TTS→可打断 的契约验证实现 |
| [z-webide](https://github.com/z-opc-foundation/z-webide) | 企业级 WebIDE 后端——Git 仓/共享目录秒变 code-server 实例，全生命周期管理 |
| [z-wf](https://github.com/z-opc-foundation/z-wf) | 自研流程引擎——不依赖 Camunda/Flowable，定义层与运行时全自研 |
