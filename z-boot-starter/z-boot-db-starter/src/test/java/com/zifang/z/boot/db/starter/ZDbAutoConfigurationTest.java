package com.zifang.z.boot.db.starter;

import com.zifang.z.boot.db.starter.testmapper.User;
import com.zifang.z.boot.db.starter.testmapper.UserMapper;
import com.zifang.z.boot.db.starter.testmapper.UserXmlMapper;
import com.zifang.util.db.mapping.Configuration;
import com.zifang.util.db.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZDbAutoConfigurationTest {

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

    @org.springframework.context.annotation.Configuration
    @ZMapperScan(basePackages = "com.zifang.z.boot.db.starter.testmapper")
    static class TestConfig {
    }
}
