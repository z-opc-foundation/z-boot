package com.zifang.z.boot.datasource.starter;

import com.alibaba.druid.pool.DruidDataSource;
import com.zifang.util.core.lang.StringUtil;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Locale;

public class ModuleDataSourceTemplate {

    /** 历史默认 typeAliasesPackage（z-ctc 遗留）；其它模块应使用带参重载传入自己的实体包。 */
    private static final String DEFAULT_TYPE_ALIASES_PACKAGE = "com.zifang.ctc.core.domain.entity";

    /** 支持的数据库方言：按 host/port/database 拼 URL 时提供默认端口、默认驱动、默认保活校验语句。 */
    protected enum DbDialect {
        MYSQL("mysql", 3306, "com.mysql.cj.jdbc.Driver", "SELECT 1"),
        MARIADB("mariadb", 3306, "org.mariadb.jdbc.Driver", "SELECT 1"),
        POSTGRESQL("postgresql", 5432, "org.postgresql.Driver", "SELECT 1"),
        SQLSERVER("sqlserver", 1433, "com.microsoft.sqlserver.jdbc.SQLServerDriver", "SELECT 1"),
        ORACLE("oracle", 1521, "oracle.jdbc.OracleDriver", "SELECT 1 FROM DUAL"),
        H2("h2", 9092, "org.h2.Driver", "SELECT 1"),
        SQLITE("sqlite", 0, "org.sqlite.JDBC", "SELECT 1");

        final String type;
        final int defaultPort;
        final String driverClass;
        final String validationQuery;

        DbDialect(String type, int defaultPort, String driverClass, String validationQuery) {
            this.type = type;
            this.defaultPort = defaultPort;
            this.driverClass = driverClass;
            this.validationQuery = validationQuery;
        }

        /** 解析 db-type 配置；不认识的方言直接拒绝（避免拼出错误的 URL 却静默生效）。 */
        static DbDialect parse(String value) {
            if (value == null || value.trim().isEmpty()) {
                return null;
            }
            String v = value.trim().toLowerCase(Locale.ROOT);
            if ("postgres".equals(v) || "pg".equals(v) || "postgresql".equals(v)) return POSTGRESQL;
            if ("mssql".equals(v) || "sqlserver".equals(v) || "sql-server".equals(v)) return SQLSERVER;
            if ("oracle".equals(v)) return ORACLE;
            if ("mysql".equals(v)) return MYSQL;
            if ("mariadb".equals(v)) return MARIADB;
            if ("h2".equals(v)) return H2;
            if ("sqlite".equals(v)) return SQLITE;
            throw new IllegalStateException("不支持的数据库方言 db-type=" + value
                    + "（支持：mysql / mariadb / postgresql / sqlserver / oracle / h2 / sqlite）");
        }

        /** 按 JDBC URL 前缀推断方言；认不出返回 null。 */
        static DbDialect fromJdbcUrl(String url) {
            if (url == null) {
                return null;
            }
            String u = url.trim().toLowerCase(Locale.ROOT);
            if (!u.startsWith("jdbc:")) {
                return null;
            }
            if (u.startsWith("jdbc:mysql:")) return MYSQL;
            if (u.startsWith("jdbc:mariadb:")) return MARIADB;
            if (u.startsWith("jdbc:postgresql:")) return POSTGRESQL;
            if (u.startsWith("jdbc:sqlserver:")) return SQLSERVER;
            if (u.startsWith("jdbc:oracle:")) return ORACLE;
            if (u.startsWith("jdbc:h2:")) return H2;
            if (u.startsWith("jdbc:sqlite:")) return SQLITE;
            return null;
        }

        /** 按驱动类名推断方言；认不出返回 null。 */
        static DbDialect fromDriver(String driverClassName) {
            if (driverClassName == null || driverClassName.trim().isEmpty()) {
                return null;
            }
            String d = driverClassName.trim().toLowerCase(Locale.ROOT);
            if (d.contains("mariadb")) return MARIADB;
            if (d.contains("mysql")) return MYSQL;
            if (d.contains("postgres")) return POSTGRESQL;
            if (d.contains("sqlserver") || d.contains("mssql")) return SQLSERVER;
            if (d.contains("oracle")) return ORACLE;
            if (d.contains("sqlite")) return SQLITE;
            if (d.contains("h2")) return H2;
            return null;
        }
    }

    protected DataSource buildDataSource(org.springframework.core.env.Environment env, String module) {
        Binder binder = Binder.get(env);
        String modulePrefix = "z.base.db." + module;
        String defaultPrefix = "z.base.db.default";

        String username = getOrDefault(binder, modulePrefix + ".username", defaultPrefix + ".username", "root");
        String password = getOrDefault(binder, modulePrefix + ".password", defaultPrefix + ".password", "");

        DruidDataSource ds = new DruidDataSource();

        // 显式方言（可选）：z.base.db.{module}.db-type -> z.base.db.default.db-type。
        // 未配时按 jdbc-url / driver-class-name 推断，都推断不出缺省 MySQL（兼容既有纯 MySQL 登记）。
        String dbTypeValue = getOrDefaultString(binder, modulePrefix + ".db-type", defaultPrefix + ".db-type", null);
        DbDialect declaredDialect = DbDialect.parse(dbTypeValue);

        // ===== 直配 JDBC URL 分支（非 MySQL / 测试库 / 特殊驱动）=====
        // 接受两种键名：jdbc-url（推荐）与 url（历史模块 / z-ctc 在用），均为 module 优先、default 回退。
        // 配了就直接按原样使用，不再拼 jdbc:mysql://host:port/database，也不默认塞 MySQL 驱动；
        // 驱动类可选配 z.base.db.{module}.driver-class-name（同样回退 default），不配则由 JDBC/Druid 自行解析。
        // 连接池其余全部参数（池大小/保活/超时/removeAbandoned）与 MySQL 分支共用。
        String jdbcUrl = firstNonBlankString(binder,
                modulePrefix + ".jdbc-url", modulePrefix + ".url",
                defaultPrefix + ".jdbc-url", defaultPrefix + ".url");
        String driverClassName = firstNonBlankString(binder,
                modulePrefix + ".driver-class-name", defaultPrefix + ".driver-class-name");
        DbDialect dialect;
        if (jdbcUrl != null) {
            ds.setUrl(jdbcUrl);
            dialect = resolveDialect(declaredDialect, jdbcUrl, driverClassName);
            // 驱动/URL 不配套必须在建池之前拦住：驱动不受理该 URL 时 driver.connect() 返回 null 不是抛异常，
            // Druid 建连线程会在 rawConn is null 上无退避死循环（z-lc 实测 8 分钟 13 GB 日志）。
            String mismatch = driverUrlMismatch(driverClassName, jdbcUrl);
            if (mismatch != null) {
                throw new IllegalStateException("数据源 " + modulePrefix + " 的驱动与 JDBC 串对不上：" + mismatch
                        + "。请检查 " + modulePrefix + ".driver-class-name 与 " + modulePrefix + ".jdbc-url/url"
                        + "（以及 z.base.db.default.* 回退项）。");
            }
            if (driverClassName != null) {
                ds.setDriverClassName(driverClassName);
            }
        } else {
            dialect = declaredDialect != null ? declaredDialect
                    : (DbDialect.fromDriver(driverClassName) != null ? DbDialect.fromDriver(driverClassName) : DbDialect.MYSQL);
            String url = buildDialectUrl(binder, modulePrefix, defaultPrefix, dialect);
            ds.setUrl(url);
            if (driverClassName != null) {
                ds.setDriverClassName(driverClassName);
            } else if (dialect != null) {
                ds.setDriverClassName(dialect.driverClass);
            }
        }

        ds.setUsername(username);
        ds.setPassword(password);
        ds.setInitialSize(getOrDefault(binder, modulePrefix + ".initial-size", defaultPrefix + ".initial-size", 5));
        ds.setMinIdle(getOrDefault(binder, modulePrefix + ".min-idle", defaultPrefix + ".min-idle", 5));
        ds.setMaxActive(getOrDefault(binder, modulePrefix + ".max-active", defaultPrefix + ".max-active", 20));
        ds.setMaxWait(getOrDefault(binder, modulePrefix + ".max-wait", defaultPrefix + ".max-wait", 60000L));

        // ===== 连接保活 — 解决远程 MySQL (Aliyun RDS) wait_timeout 杀掉空闲连接导致的 200ms+ 抖动 =====
        // 不配置时: 池里 5 个 min-idle 连接会被服务端 wait_timeout 关闭, 借出时第一次查询要重建连接 (≈200ms 抖动).
        // 加上 testWhileIdle + keepAlive 后, 池子每 30s 自动发 SELECT 1 验证 + 主动 keep-alive, 借出永远是热连接.
        ds.setTestWhileIdle(true);
        ds.setTimeBetweenEvictionRunsMillis(30000L);    // 30s 跑一次空闲连接扫描
        ds.setMinEvictableIdleTimeMillis(60000L);       // 空闲 > 60s 才视为可驱逐
        ds.setKeepAlive(true);                          // Druid 1.2+: 主动给 minIdle 连接发心跳
        // 校验语句：显式配置优先（z.base.db.{module}.validation-query / default），否则按方言取默认
        // （Oracle 需 FROM DUAL，其余 MySQL/MariaDB/PostgreSQL/SQL Server/H2/SQLite 均可用 SELECT 1）。
        String validationQuery = firstNonBlankString(binder,
                modulePrefix + ".validation-query", defaultPrefix + ".validation-query");
        if (validationQuery == null) {
            validationQuery = dialect != null ? dialect.validationQuery : "SELECT 1";
        }
        ds.setValidationQuery(validationQuery);
        ds.setValidationQueryTimeout(3000);             // 校验超时 3s
        ds.setTestOnBorrow(false);                      // 借出时不再做 SELECT 1 (依赖 testWhileIdle)
        ds.setTestOnReturn(false);
        ds.setPoolPreparedStatements(true);
        ds.setMaxPoolPreparedStatementPerConnectionSize(20);
        // 可配置: 默认关闭 removeAbandoned，避免 Druid 启动时输 出
        // "removeAbandoned is true, not use in production" 警告。需要在生产排查连接泄漏时
        // 通过 z.base.db.{module}.remove-abandoned=true 显式开启（保留连接超时 5 分钟）。
        boolean removeAbandoned = getOrDefault(binder,
                modulePrefix + ".remove-abandoned", defaultPrefix + ".remove-abandoned", false);
        ds.setRemoveAbandoned(removeAbandoned);
        ds.setRemoveAbandonedTimeout(getOrDefault(binder,
                modulePrefix + ".remove-abandoned-timeout",
                defaultPrefix + ".remove-abandoned-timeout", 300));

        return ds;
    }

    /** 方言判定：显式 db-type > URL 前缀 > 驱动类名；都认不出返回 null（调用方按 MySQL 兼容口径）。 */
    private DbDialect resolveDialect(DbDialect declared, String jdbcUrl, String driverClassName) {
        if (declared != null) {
            return declared;
        }
        DbDialect byUrl = DbDialect.fromJdbcUrl(jdbcUrl);
        if (byUrl != null) {
            return byUrl;
        }
        DbDialect byDriver = DbDialect.fromDriver(driverClassName);
        if (byDriver != null) {
            return byDriver;
        }
        return null;
    }

    /** 按方言用 host/port/database（+ connect/socket timeout）拼 JDBC URL。MySQL 分支与历史格式逐字一致。 */
    private String buildDialectUrl(Binder binder, String modulePrefix, String defaultPrefix, DbDialect dialect) {
        DbDialect d = dialect == null ? DbDialect.MYSQL : dialect;
        if (d == DbDialect.SQLITE) {
            String database = getOrDefaultString(binder, modulePrefix + ".database", defaultPrefix + ".database", "");
            String trimmed = StringUtil.trimToEmpty(database);
            return trimmed.startsWith("jdbc:sqlite:") ? trimmed : "jdbc:sqlite:" + trimmed;
        }
        if (d == DbDialect.H2) {
            String database = getOrDefaultString(binder, modulePrefix + ".database", defaultPrefix + ".database", "");
            String db = StringUtil.trimToEmpty(database);
            String explicitHost = firstNonBlankString(binder, modulePrefix + ".host", defaultPrefix + ".host");
            if (explicitHost != null) {
                Integer port = getOrDefault(binder, modulePrefix + ".port", defaultPrefix + ".port", d.defaultPort);
                return "jdbc:h2:tcp://" + explicitHost + ":" + port + "/" + db;
            }
            if (db.startsWith("mem:") || db.startsWith("file:") || db.startsWith("tcp:") || db.startsWith("~/")
                    || db.startsWith("./") || db.startsWith("jdbc:h2:")) {
                return db.startsWith("jdbc:h2:") ? db : "jdbc:h2:" + db;
            }
            return "jdbc:h2:file:" + db;
        }
        String host = getOrDefault(binder, modulePrefix + ".host", defaultPrefix + ".host", "localhost");
        Integer port = getOrDefault(binder, modulePrefix + ".port", defaultPrefix + ".port", d.defaultPort);
        String database = getOrDefault(binder, modulePrefix + ".database", defaultPrefix + ".database", "");
        switch (d) {
            case POSTGRESQL:
                return String.format("jdbc:postgresql://%s:%d/%s", host, port, database);
            case SQLSERVER:
                return String.format("jdbc:sqlserver://%s:%d;databaseName=%s", host, port, database);
            case ORACLE:
                return String.format("jdbc:oracle:thin:@//%s:%d/%s", host, port, database);
            case MARIADB:
            case MYSQL:
            default: {
                // ===== JDBC 超时上限（2026-10-22 · TASK-20261021-026）=====
                // 阿里云 RDS 抖动时 Connector/J 的 connectTimeout/socketTimeout 默认 0 = 无限等待，
                // 建连线程卡在 Socket.connect 上 ⇒ 健康端点 15.9 分钟无响应 ⇒ 容器被 liveness 重启。
                // URL 显式带上毫秒级上限（可配 z.base.db.{module}.connect-timeout / socket-timeout）。
                Integer connectTimeout = getOrDefault(binder, modulePrefix + ".connect-timeout", defaultPrefix + ".connect-timeout", 3000);
                Integer socketTimeout = getOrDefault(binder, modulePrefix + ".socket-timeout", defaultPrefix + ".socket-timeout", 10000);
                String scheme = d == DbDialect.MARIADB ? "mariadb" : "mysql";
                return String.format("jdbc:%s://%s:%d/%s?serverTimezone=UTC&useUnicode=true&characterEncoding=utf-8&connectTimeout=%d&socketTimeout=%d",
                        scheme, host, port, database, connectTimeout, socketTimeout);
            }
        }
    }

    /**
     * 驱动与 URL 配套性检查：只有两边都能识别且明显对不上才返回说明，其余返回 null（不拦）。
     * 与 z-lc DataSourceConfigGuard 同口径（mariadb 驱动受理 jdbc:mysql:// 兼容档）。
     */
    static String driverUrlMismatch(String driverClassName, String jdbcUrl) {
        if (driverClassName == null || jdbcUrl == null) {
            return null;
        }
        DbDialect driverDialect = DbDialect.fromDriver(driverClassName);
        DbDialect urlDialect = DbDialect.fromJdbcUrl(jdbcUrl);
        if (driverDialect == null || urlDialect == null || driverDialect == urlDialect) {
            return null;
        }
        if (driverDialect == DbDialect.MARIADB && urlDialect == DbDialect.MYSQL) {
            return null;
        }
        return "驱动 " + driverClassName + " 属于 " + driverDialect.type + " 系列，而 URL 是 " + urlDialect.type
                + " 系列（" + maskJdbcUrl(jdbcUrl) + "）";
    }

    /** 报错用的 URL 脱敏：去掉查询参数与 userinfo，避免把凭证抄进异常日志。 */
    private static String maskJdbcUrl(String url) {
        String u = url.trim();
        int cut = u.length();
        int q = u.indexOf('?');
        if (q >= 0) cut = Math.min(cut, q);
        int s = u.indexOf(';');
        if (s >= 0) cut = Math.min(cut, s);
        u = u.substring(0, cut);
        int at = u.lastIndexOf('@');
        int scheme = u.indexOf("://");
        if (at >= 0 && scheme >= 0 && scheme < at) {
            u = u.substring(0, scheme + 3) + u.substring(at + 1);
        }
        return u;
    }

    protected MybatisSqlSessionFactoryBean buildSqlSessionFactory(DataSource ds) throws Exception {
        return buildSqlSessionFactory(ds, DEFAULT_TYPE_ALIASES_PACKAGE);
    }

    /**
     * 带 typeAliasesPackage 的 SqlSessionFactory 构建重载。
     * 单参版本保留（历史默认包 com.zifang.ctc.core.domain.entity），新模块请传自己的
     * {@code <base>.core.domain.entity}，避免别名扫描落在别人的包上。
     */
    protected MybatisSqlSessionFactoryBean buildSqlSessionFactory(DataSource ds, String typeAliasesPackage) throws Exception {
        MybatisSqlSessionFactoryBean factoryBean = new MybatisSqlSessionFactoryBean();
        factoryBean.setDataSource(ds);
        factoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:/mapper/**/*.xml"));
        if (typeAliasesPackage != null && !typeAliasesPackage.trim().isEmpty()) {
            factoryBean.setTypeAliasesPackage(typeAliasesPackage.trim());
        }
        return factoryBean;
    }

    /**
     * 为模块数据源构建事务管理器（DataSourceTransactionManager）。
     * 宿主排除了 DataSourceTransactionManagerAutoConfiguration 时，模块直接注册返回的实例即可，
     * 免去各处手写 new DataSourceTransactionManager() + setDataSource 的样板。
     */
    protected PlatformTransactionManager buildTransactionManager(DataSource ds) {
        return new DataSourceTransactionManager(ds);
    }

    protected <T> T getOrDefault(Binder binder, String moduleKey, String defaultKey, T defaultValue) {
        return binder.bind(moduleKey, (Class<T>) defaultValue.getClass())
                .orElseGet(() -> binder.bind(defaultKey, (Class<T>) defaultValue.getClass()).orElse(defaultValue));
    }

    /** 可空字符串配置读取：moduleKey 优先，其次 defaultKey，都未配返回 defaultValue（可为 null）。 */
    protected String getOrDefaultString(Binder binder, String moduleKey, String defaultKey, String defaultValue) {
        return binder.bind(moduleKey, String.class)
                .orElseGet(() -> binder.bind(defaultKey, String.class).orElse(defaultValue));
    }

    /** 依次尝试多个 key，返回第一个非空白字符串（去首尾空白），都未配返回 null。 */
    private static String firstNonBlankString(Binder binder, String... keys) {
        for (String key : keys) {
            String v = binder.bind(key, String.class).orElse(null);
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return null;
    }
}
