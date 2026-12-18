package com.zifang.z.boot.db.starter;

import com.zifang.z.boot.db.starter.testmapper.User;
import com.zifang.z.boot.db.starter.testmapper.UserMapper;
import com.zifang.z.boot.db.starter.testmapper.UserXmlMapper;
import com.alibaba.druid.pool.DruidDataSource;
import com.zifang.util.db.mapping.Configuration;
import com.zifang.util.db.plugin.PageContext;
import com.zifang.util.db.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.h2.jdbcx.JdbcDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZDbAutoConfigurationTest {

    private static final String[] BASE_PROPS = {
            "z.db.module=startertest",
            "z.base.db.startertest.url=jdbc:h2:mem:zdb_starter_test;DB_CLOSE_DELAY=-1",
            "z.base.db.startertest.driver-class-name=org.h2.Driver",
            "z.base.db.startertest.username=sa",
            "z.base.db.startertest.password=",
            "z.base.db.startertest.initial-size=1",
            "z.base.db.startertest.max-active=10"
    };

    private static ApplicationContextRunner baseRunner(String dbName, String... extra) {
        List<String> props = new ArrayList<>();
        props.add("z.db.module=startertest");
        props.add("z.base.db.startertest.url=jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1");
        props.add("z.base.db.startertest.driver-class-name=org.h2.Driver");
        props.add("z.base.db.startertest.username=sa");
        props.add("z.base.db.startertest.password=");
        props.add("z.base.db.startertest.initial-size=1");
        props.add("z.base.db.startertest.max-active=10");
        props.addAll(List.of(extra));
        return new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ZDbAutoConfiguration.class))
                .withPropertyValues(props.toArray(new String[0]));
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ZDbAutoConfiguration.class))
            .withUserConfiguration(TestConfig.class)
            .withPropertyValues(
                    "z.db.module=startertest",
                    "z.base.db.startertest.url=jdbc:h2:mem:zdb_starter_test;DB_CLOSE_DELAY=-1",
                    "z.base.db.startertest.driver-class-name=org.h2.Driver",
                    "z.base.db.startertest.username=sa",
                    "z.base.db.startertest.password=",
                    "z.base.db.startertest.initial-size=1",
                    "z.base.db.startertest.max-active=5");

    private static void initSchema(DataSource dataSource) {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP TABLE IF EXISTS t_user");
        jdbc.execute("CREATE TABLE t_user (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(64), age INT)");
    }

    @Test
    void autoConfiguresDataSourceFactoryTemplateAndMapperBeans() {
        runner.run(context -> {
            assertNotNull(context.getBean(DataSource.class));
            assertNotNull(context.getBean(Configuration.class));
            assertNotNull(context.getBean(SqlSessionFactory.class));
            assertNotNull(context.getBean(SqlSessionTemplate.class));
            assertNotNull(context.getBean(PlatformTransactionManager.class));
            initSchema(context.getBean(DataSource.class));

            UserMapper mapper = context.getBean(UserMapper.class);
            UserXmlMapper xmlMapper = context.getBean(UserXmlMapper.class);
            assertEquals(1, mapper.insert(new User("alice", 30)));
            assertEquals(1, mapper.insert(new User("bob", 20)));

            assertEquals(1, mapper.findByMinAge(25).size());
            assertEquals("alice", mapper.findByMinAge(25).get(0).getName());
            assertEquals(2L, mapper.count());

            assertEquals(2L, xmlMapper.countAll());
            assertEquals(2, xmlMapper.findAll().size());
            assertEquals("bob", xmlMapper.findByName("bob").getName());
        });
    }

    @Test
    void nonTransactionalWritesAutoCommit() {
        runner.run(context -> {
            initSchema(context.getBean(DataSource.class));
            UserMapper mapper = context.getBean(UserMapper.class);
            mapper.insert(new User("persisted", 18));
            assertEquals(1L, mapper.count());
        });
    }

    @Test
    void transactionTemplateRollsBackAndCommits() {
        runner.run(context -> {
            initSchema(context.getBean(DataSource.class));
            TransactionTemplate tx = context.getBean(TransactionTemplate.class);
            UserMapper mapper = context.getBean(UserMapper.class);

            tx.executeWithoutResult(status -> {
                mapper.insert(new User("rolled-back", 40));
                assertEquals(1L, mapper.count());
                status.setRollbackOnly();
            });
            assertEquals(0L, mapper.count());

            tx.executeWithoutResult(status -> mapper.insert(new User("committed", 41)));
            assertEquals(1L, mapper.count());
            assertTrue(mapper.findByMinAge(41).stream().anyMatch(u -> "committed".equals(u.getName())));
        });
    }

    @Test
    void mapperPackagesPropertyRegistersMapperBeansWithoutMapperScan() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ZDbAutoConfiguration.class))
                .withPropertyValues(
                        "z.db.module=startertest",
                        "z.db.mapper-packages=com.zifang.z.boot.db.starter.testmapper",
                        "z.base.db.startertest.url=jdbc:h2:mem:zdb_starter_pkg;DB_CLOSE_DELAY=-1",
                        "z.base.db.startertest.driver-class-name=org.h2.Driver",
                        "z.base.db.startertest.username=sa",
                        "z.base.db.startertest.password=",
                        "z.base.db.startertest.initial-size=1",
                        "z.base.db.startertest.max-active=5")
                .run(context -> {
                    initSchema(context.getBean(DataSource.class));
                    UserMapper mapper = context.getBean(UserMapper.class);
                    mapper.insert(new User("pkg", 50));
                    assertEquals(1L, mapper.count());
                    assertTrue(context.getBean(Configuration.class)
                            .isMapperRegistered(com.zifang.z.boot.db.starter.testmapper.UserXmlMapper.class));
                });
    }

    @Test
    void paginationInterceptorActiveThroughTemplate() {
        baseRunner("zdb_starter_page").withUserConfiguration(TestConfig.class).run(context -> {
            initSchema(context.getBean(DataSource.class));
            UserMapper mapper = context.getBean(UserMapper.class);
            for (int i = 1; i <= 15; i++) {
                mapper.insert(new User("u" + i, 19 + i));
            }
            PageContext.PageParam param = PageContext.start(2, 5);
            List<User> page;
            try {
                page = mapper.findAll();
            } finally {
                PageContext.clear();
            }
            assertEquals(5, page.size());
            assertEquals("u6", page.get(0).getName());
            assertEquals("u10", page.get(4).getName());
            assertEquals(Long.valueOf(15L), param.getTotal());
            assertNull(PageContext.current());
        });
    }

    @Test
    void customizerBeanApplied() {
        baseRunner("zdb_starter_customizer", "z.db.pagination-enabled=false")
                .withUserConfiguration(TestConfig.class, CustomizerConfig.class)
                .run(context -> {
                    Configuration configuration = context.getBean(Configuration.class);
                    assertTrue(configuration.isCallSettersOnNulls());
                    assertEquals(1, configuration.getInterceptors().size());
                });
    }

    @Test
    void userDataSourceBeanTakesPrecedence() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ZDbAutoConfiguration.class))
                .withUserConfiguration(CustomDataSourceConfig.class, TestConfig.class)
                .run(context -> {
                    DataSource ds = context.getBean(DataSource.class);
                    assertTrue(ds instanceof JdbcDataSource, "应复用用户自定义 DataSource，而不是创建 Druid");
                    initSchema(ds);
                    UserMapper mapper = context.getBean(UserMapper.class);
                    mapper.insert(new User("custom-ds", 60));
                    assertEquals(1L, mapper.count());
                });
    }

    @Test
    void disabledPropertySkipsAutoConfiguration() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ZDbAutoConfiguration.class))
                .withUserConfiguration(EmptyConfig.class)
                .withPropertyValues("z.db.enabled=false")
                .run(context -> {
                    assertTrue(context.getBeansOfType(Configuration.class).isEmpty());
                    assertTrue(context.getBeansOfType(SqlSessionFactory.class).isEmpty());
                    assertTrue(context.getBeansOfType(SqlSessionTemplate.class).isEmpty());
                    assertTrue(context.getBeansOfType(DataSource.class).isEmpty());
                });
    }

    @Test
    void customMapperLocationsAndDirectTemplateApis() {
        baseRunner("zdb_starter_locations",
                "z.db.mapper-locations=classpath*:/custom/**/*.xml")
                .withUserConfiguration(EmptyConfig.class)
                .run(context -> {
                    SqlSessionTemplate template = context.getBean(SqlSessionTemplate.class);
                    assertTrue(template.getConfiguration().hasStatement("customNs.listAll"));
                    assertFalse(template.getConfiguration().hasStatement(
                            "com.zifang.z.boot.db.starter.testmapper.UserXmlMapper.findAll"));
                    initSchema(context.getBean(DataSource.class));
                    new JdbcTemplate(context.getBean(DataSource.class))
                            .update("INSERT INTO t_user(name, age) VALUES(?, ?)", "direct", 70);
                    List<User> rows = template.selectList("customNs.listAll");
                    assertEquals(1, rows.size());
                    assertEquals("direct", rows.get(0).getName());
                    Map<Long, User> byId = template.selectMap("customNs.listAll", null, "id");
                    assertEquals(1, byId.size());
                    User user = template.selectOne("customNs.listAll");
                    assertEquals("direct", user.getName());
                });
    }

    @Test
    void declarativeTransactionalRollsBackAndCommits() {
        baseRunner("zdb_starter_declarative").withUserConfiguration(TxConfig.class).run(context -> {
            initSchema(context.getBean(DataSource.class));
            TxService service = context.getBean(TxService.class);
            UserMapper mapper = context.getBean(UserMapper.class);

            assertThrows(IllegalStateException.class, () -> service.insertThenFail(new User("rollback", 80)));
            assertEquals(0L, mapper.count());

            service.insertThenOk(new User("commit", 81));
            assertEquals(1L, mapper.count());
            assertEquals("commit", mapper.findAll().get(0).getName());
        });
    }

    @Test
    void concurrentMapperUseReleasesConnections() {
        baseRunner("zdb_starter_concurrent").withUserConfiguration(TestConfig.class).run(context -> {
            initSchema(context.getBean(DataSource.class));
            UserMapper mapper = context.getBean(UserMapper.class);
            ExecutorService pool = Executors.newFixedThreadPool(4);
            try {
                List<Future<?>> futures = new ArrayList<>();
                for (int t = 0; t < 4; t++) {
                    final int tid = t;
                    futures.add(pool.submit(() -> {
                        for (int i = 0; i < 3; i++) {
                            mapper.insert(new User("t" + tid + "-" + i, 20 + i));
                        }
                    }));
                }
                for (Future<?> f : futures) f.get(15, TimeUnit.SECONDS);
            } finally {
                pool.shutdownNow();
            }
            assertEquals(12L, mapper.count());
            DruidDataSource druid = (DruidDataSource) context.getBean(DataSource.class);
            assertEquals(0, druid.getActiveCount());
        });
    }

    @org.springframework.context.annotation.Configuration
    static class CustomizerConfig {
        @Bean
        ZDbCustomizer zDbCustomizer() {
            return configuration -> {
                configuration.setCallSettersOnNulls(true);
                configuration.addInterceptor(new com.zifang.util.db.plugin.Interceptor() {
                    @Override
                    public Object intercept(com.zifang.util.db.plugin.Invocation invocation) throws Throwable {
                        return invocation.proceed();
                    }
                });
            };
        }
    }

    @org.springframework.context.annotation.Configuration
    static class CustomDataSourceConfig {
        @Bean
        DataSource customDataSource() {
            JdbcDataSource ds = new JdbcDataSource();
            ds.setURL("jdbc:h2:mem:zdb_starter_custom_ds;DB_CLOSE_DELAY=-1");
            ds.setUser("sa");
            ds.setPassword("");
            return ds;
        }
    }

    @org.springframework.context.annotation.Configuration
    static class EmptyConfig {
    }

    @org.springframework.context.annotation.Configuration
    @EnableTransactionManagement
    @ZMapperScan(basePackages = "com.zifang.z.boot.db.starter.testmapper")
    static class TxConfig {
        @Bean
        TxService txService(UserMapper mapper) {
            return new TxService(mapper);
        }
    }

    static class TxService {
        private final UserMapper mapper;

        TxService(UserMapper mapper) {
            this.mapper = mapper;
        }

        @Transactional
        public void insertThenFail(User user) {
            mapper.insert(user);
            throw new IllegalStateException("boom");
        }

        @Transactional
        public void insertThenOk(User user) {
            mapper.insert(user);
        }
    }

    @org.springframework.context.annotation.Configuration
    @ZMapperScan(basePackages = "com.zifang.z.boot.db.starter.testmapper")
    static class TestConfig {
    }
}
