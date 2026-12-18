package com.zifang.z.boot.db.starter;

import com.alibaba.druid.pool.DruidDataSource;
import com.zifang.z.boot.db.starter.testmapper.User;
import com.zifang.z.boot.db.starter.testmapper.UserMapper;
import com.zifang.z.boot.db.starter.testmapper.UserXmlMapper;
import com.zifang.util.db.plugin.PageContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** z-boot-db-starter（Druid + z-util-jdbc + Spring 事务）全套跑在 z-db JDBC 驱动之上。 */
class ZDbStarterWithZDbTest {

    @TempDir
    Path dir;

    private ApplicationContextRunner runnerFor(Path dataDir, String... extra) {
        List<String> props = new ArrayList<>(List.of(
                "z.db.module=starterzdb",
                "z.base.db.starterzdb.url=jdbc:zdb:file:" + dataDir,
                "z.base.db.starterzdb.driver-class-name=com.zifang.z.db.jdbc.ZDbDriver",
                "z.base.db.starterzdb.username=",
                "z.base.db.starterzdb.password=",
                "z.base.db.starterzdb.initial-size=1",
                "z.base.db.starterzdb.max-active=5"));
        props.addAll(List.of(extra));
        return new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ZDbAutoConfiguration.class))
                .withUserConfiguration(MapperConfig.class)
                .withPropertyValues(props.toArray(new String[0]));
    }

    private static void initSchema(DataSource dataSource) {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP TABLE IF EXISTS t_user");
        jdbc.execute("CREATE TABLE t_user (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(64), age INT)");
    }

    @Test
    void mapperXmlPaginationTransactionAndPersistence() {
        runnerFor(dir).run(context -> {
            DataSource dataSource = context.getBean(DataSource.class);
            assertTrue(dataSource instanceof DruidDataSource);
            initSchema(dataSource);

            UserMapper mapper = context.getBean(UserMapper.class);
            UserXmlMapper xmlMapper = context.getBean(UserXmlMapper.class);
            assertEquals(1, mapper.insert(new User("alice", 30)));
            assertEquals(1, mapper.insert(new User("bob", 20)));
            assertEquals("alice", mapper.findByMinAge(25).get(0).getName());
            assertEquals(2L, xmlMapper.countAll());
            assertEquals("bob", xmlMapper.findByName("bob").getName());

            for (int i = 1; i <= 10; i++) {
                assertEquals(1, mapper.insert(new User("u" + i, 20 + i)));
            }
            PageContext.PageParam param = PageContext.start(2, 5);
            List<User> page;
            try {
                page = mapper.findAll();
            } finally {
                PageContext.clear();
            }
            assertEquals(5, page.size());
            assertEquals("u4", page.get(0).getName());
            assertEquals("u8", page.get(4).getName());
            assertEquals(Long.valueOf(12L), param.getTotal());

            TransactionTemplate tx = context.getBean(TransactionTemplate.class);
            tx.executeWithoutResult(status -> {
                mapper.insert(new User("rolled-back", 99));
                status.setRollbackOnly();
            });
            assertEquals(12L, mapper.count());
            tx.executeWithoutResult(status -> mapper.insert(new User("committed", 98)));
            assertEquals(13L, mapper.count());

            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            List<Map<String, Object>> binlog = jdbc.queryForList("SHOW BINLOG LIMIT 5");
            assertEquals(5, binlog.size());
            assertTrue(binlog.get(0).containsKey("event_type"));
            List<Map<String, Object>> recovery = jdbc.queryForList("SHOW RECOVERY");
            assertTrue(recovery.size() >= 1);

            ((DruidDataSource) dataSource).close();
        });

        runnerFor(dir).run(context -> {
            DataSource dataSource = context.getBean(DataSource.class);
            UserMapper mapper = context.getBean(UserMapper.class);
            UserXmlMapper xmlMapper = context.getBean(UserXmlMapper.class);
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            assertEquals(13L, mapper.count());
            assertEquals("alice", xmlMapper.findByName("alice").getName());
            assertEquals("committed", xmlMapper.findByName("committed").getName());
            assertTrue(jdbc.queryForList("SHOW RECOVERY").size() >= 1);
            ((DruidDataSource) dataSource).close();
        });
    }

    @Test
    void concurrentMapperUseReleasesConnections() {
        runnerFor(dir).run(context -> {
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
            assertNotNull(druid);
            druid.close();
        });
    }

    @Configuration
    @ZMapperScan(basePackages = "com.zifang.z.boot.db.starter.testmapper")
    static class MapperConfig {
    }
}
