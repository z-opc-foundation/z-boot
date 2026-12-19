package com.zifang.z.boot.datasource.starter;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ModuleDataSourceTemplate 扩展能力单测：
 * 1) jdbc-url / driver-class-name 直配分支（H2 内存库，不拼 MySQL URL、不塞 MySQL 驱动）；
 * 2) 未配 jdbc-url 时 MySQL 分支行为保持不变（URL 拼接 + connect/socket timeout）；
 * 3) typeAliasesPackage 重载（单参默认值保留）；
 * 4) buildTransactionManager 返回可用的事务管理器（提交/回滚）。
 */
class ModuleDataSourceTemplateTest {

    private static final String H2_URL = "jdbc:h2:mem:zds_template;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";

    private final ModuleDataSourceTemplate template = new ModuleDataSourceTemplate();

    private DataSource ds(MockEnvironment env, String module) {
        return template.buildDataSource(env, module);
    }

    private static Object readField(Object target, String name) throws Exception {
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    void jdbcUrlBranchUsesGivenUrlAndDriverWithoutMysqlSynthesis() throws Exception {
        MockEnvironment env = new MockEnvironment()
                .withProperty("z.base.db.h2test.jdbc-url", H2_URL)
                .withProperty("z.base.db.h2test.driver-class-name", "org.h2.Driver")
                .withProperty("z.base.db.h2test.username", "sa")
                .withProperty("z.base.db.h2test.password", "")
                .withProperty("z.base.db.h2test.initial-size", "1")
                .withProperty("z.base.db.h2test.min-idle", "1")
                .withProperty("z.base.db.h2test.max-active", "3");

        DataSource ds = ds(env, "h2test");
        assertTrue(ds instanceof DruidDataSource);
        DruidDataSource druid = (DruidDataSource) ds;
        assertEquals(H2_URL, druid.getUrl());
        assertEquals("org.h2.Driver", druid.getDriverClassName());
        assertEquals("sa", druid.getUsername());
        assertEquals(1, druid.getInitialSize());
        assertEquals(3, druid.getMaxActive());
        try (Connection c = druid.getConnection(); Statement st = c.createStatement()) {
            assertTrue(st.execute("SELECT 1"));
        }
    }

    @Test
    void jdbcUrlFallsBackToDefaultModuleKeyAndDriverOptional() throws Exception {
        MockEnvironment env = new MockEnvironment()
                .withProperty("z.base.db.default.jdbc-url", H2_URL)
                .withProperty("z.base.db.default.username", "sa")
                .withProperty("z.base.db.default.password", "")
                .withProperty("z.base.db.child.initial-size", "1")
                .withProperty("z.base.db.child.min-idle", "1")
                .withProperty("z.base.db.child.max-active", "2");
        DataSource ds = ds(env, "child");
        DruidDataSource druid = (DruidDataSource) ds;
        assertEquals(H2_URL, druid.getUrl());
        String driver = druid.getDriverClassName();
        assertTrue(driver == null || !driver.contains("mysql"), "driver should not default to MySQL: " + driver);
        try (Connection c = druid.getConnection(); Statement st = c.createStatement()) {
            assertTrue(st.execute("SELECT 1"));
        }
    }

    @Test
    void mysqlBranchUnchangedWhenNoJdbcUrl() throws Exception {
        MockEnvironment env = new MockEnvironment()
                .withProperty("z.base.db.default.host", "127.0.0.1")
                .withProperty("z.base.db.default.port", "3307")
                .withProperty("z.base.db.default.database", "z_demo")
                .withProperty("z.base.db.default.username", "u")
                .withProperty("z.base.db.default.password", "p")
                .withProperty("z.base.db.demo.host", "10.0.0.9")
                .withProperty("z.base.db.demo.connect-timeout", "1500")
                .withProperty("z.base.db.demo.initial-size", "1")
                .withProperty("z.base.db.demo.max-active", "2");
        DataSource ds = ds(env, "demo");
        DruidDataSource druid = (DruidDataSource) ds;
        assertEquals("jdbc:mysql://10.0.0.9:3307/z_demo?serverTimezone=UTC&useUnicode=true&characterEncoding=utf-8&connectTimeout=1500&socketTimeout=10000",
                druid.getUrl());
        assertEquals("com.mysql.cj.jdbc.Driver", druid.getDriverClassName());
        assertEquals("u", druid.getUsername());
        assertEquals("p", druid.getPassword());
    }

    @Test
    void typeAliasesPackageOverloadAndDefaultCompat() throws Exception {
        DataSource ds = ds(new MockEnvironment()
                .withProperty("z.base.db.demo.jdbc-url", H2_URL)
                .withProperty("z.base.db.demo.username", "sa"), "demo");

        MybatisSqlSessionFactoryBean custom = template.buildSqlSessionFactory(ds, "com.zifang.z.demo.core.domain.entity");
        assertEquals("com.zifang.z.demo.core.domain.entity", readField(custom, "typeAliasesPackage"));
        assertNotNull(custom.getObject());

        MybatisSqlSessionFactoryBean legacy = template.buildSqlSessionFactory(ds);
        assertEquals("com.zifang.ctc.core.domain.entity", readField(legacy, "typeAliasesPackage"));
    }

    @Test
    void buildTransactionManagerCommitsAndRollsBack() throws Exception {
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(H2_URL);
        ds.setUsername("sa");
        ds.setInitialSize(1);
        ds.setMinIdle(1);
        ds.setMaxActive(2);

        PlatformTransactionManager tm = template.buildTransactionManager(ds);
        assertNotNull(tm);
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        jdbc.execute("DROP TABLE IF EXISTS t_tpl_tx");
        jdbc.execute("CREATE TABLE t_tpl_tx (id INT PRIMARY KEY, name VARCHAR(32))");
        TransactionTemplate tt = new TransactionTemplate(tm);

        // 提交
        tt.executeWithoutResult(status -> jdbc.update("INSERT INTO t_tpl_tx VALUES (1, 'ok')"));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM t_tpl_tx", Integer.class));

        // 回滚：事务内插入后抛异常，行数应保持 1
        assertThrows(IllegalStateException.class, () -> tt.executeWithoutResult(status -> {
            jdbc.update("INSERT INTO t_tpl_tx VALUES (2, 'rollback')");
            assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM t_tpl_tx", Integer.class));
            throw new IllegalStateException("boom");
        }));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM t_tpl_tx", Integer.class));
        jdbc.execute("DROP TABLE IF EXISTS t_tpl_tx");
    }
}
