package com.zifang.z.boot.db.starter;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;

/**
 * 按 z.base.db.{module}.* → z.base.db.default.* 回退约定构建 Druid 数据源，
 * 默认参数与 ModuleDataSourceTemplate 保持一致；支持 url / jdbc-url 直连覆盖（非 MySQL 场景）。
 */
final class ZDbDataSourceFactory {

    private ZDbDataSourceFactory() {
    }

    static DataSource build(Environment env, String module) {
        Binder binder = Binder.get(env);
        String mod = module == null || module.isEmpty() ? "default" : module;
        String modulePrefix = "z.base.db." + mod;
        String defaultPrefix = "z.base.db.default";

        String username = getOrDefault(binder, modulePrefix + ".username", defaultPrefix + ".username", "root");
        String password = getOrDefault(binder, modulePrefix + ".password", defaultPrefix + ".password", "");
        String connectTimeout = getOrDefault(binder, modulePrefix + ".connect-timeout", defaultPrefix + ".connect-timeout", "3000");
        String socketTimeout = getOrDefault(binder, modulePrefix + ".socket-timeout", defaultPrefix + ".socket-timeout", "10000");

        String url = getOptional(binder, modulePrefix + ".url", defaultPrefix + ".url");
        if (url == null) url = getOptional(binder, modulePrefix + ".jdbc-url", defaultPrefix + ".jdbc-url");
        String driver = getOptional(binder, modulePrefix + ".driver-class-name", defaultPrefix + ".driver-class-name");
        if (url == null) {
            String host = getOrDefault(binder, modulePrefix + ".host", defaultPrefix + ".host", "localhost");
            Integer port = getOrDefault(binder, modulePrefix + ".port", defaultPrefix + ".port", 3306);
            String database = getOrDefault(binder, modulePrefix + ".database", defaultPrefix + ".database", "");
            url = String.format("jdbc:mysql://%s:%d/%s?serverTimezone=UTC&useUnicode=true&characterEncoding=utf-8&connectTimeout=%s&socketTimeout=%s",
                    host, port, database, connectTimeout, socketTimeout);
            if (driver == null) driver = "com.mysql.cj.jdbc.Driver";
        }

        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        if (driver != null && !driver.isEmpty()) ds.setDriverClassName(driver);
        ds.setInitialSize(getOrDefault(binder, modulePrefix + ".initial-size", defaultPrefix + ".initial-size", 5));
        ds.setMinIdle(getOrDefault(binder, modulePrefix + ".min-idle", defaultPrefix + ".min-idle", 5));
        ds.setMaxActive(getOrDefault(binder, modulePrefix + ".max-active", defaultPrefix + ".max-active", 20));
        ds.setMaxWait(getOrDefault(binder, modulePrefix + ".max-wait", defaultPrefix + ".max-wait", 60000L));

        ds.setTestWhileIdle(true);
        ds.setTimeBetweenEvictionRunsMillis(30000L);
        ds.setMinEvictableIdleTimeMillis(60000L);
        ds.setKeepAlive(true);
        ds.setValidationQuery("SELECT 1");
        ds.setValidationQueryTimeout(3000);
        ds.setTestOnBorrow(false);
        ds.setTestOnReturn(false);
        ds.setPoolPreparedStatements(true);
        ds.setMaxPoolPreparedStatementPerConnectionSize(20);
        boolean removeAbandoned = getOrDefault(binder, modulePrefix + ".remove-abandoned", defaultPrefix + ".remove-abandoned", false);
        ds.setRemoveAbandoned(removeAbandoned);
        ds.setRemoveAbandonedTimeout(getOrDefault(binder,
                modulePrefix + ".remove-abandoned-timeout", defaultPrefix + ".remove-abandoned-timeout", 300));
        return ds;
    }

    private static <T> T getOrDefault(Binder binder, String moduleKey, String defaultKey, T defaultValue) {
        @SuppressWarnings("unchecked")
        Class<T> type = (Class<T>) defaultValue.getClass();
        return binder.bind(moduleKey, type)
                .orElseGet(() -> binder.bind(defaultKey, type).orElse(defaultValue));
    }

    private static String getOptional(Binder binder, String moduleKey, String defaultKey) {
        return binder.bind(moduleKey, String.class)
                .orElseGet(() -> binder.bind(defaultKey, String.class).orElse(null));
    }
}
