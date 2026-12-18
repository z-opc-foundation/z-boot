package com.zifang.z.boot.db.starter;

import com.zifang.util.db.plugin.PaginationInterceptor;
import com.zifang.util.db.session.DefaultSqlSessionFactory;
import com.zifang.util.db.session.SqlSessionFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * z-util-jdbc 自研数据库框架自动装配：
 * DataSource（z.base.db.* 约定）→ Configuration（Mapper XML / 接口 / 拦截器）→
 * SqlSessionFactory → SqlSessionTemplate + 声明式事务管理器。
 */
@AutoConfiguration(before = {DataSourceAutoConfiguration.class, DataSourceTransactionManagerAutoConfiguration.class})
@ConditionalOnClass({com.zifang.util.db.mapping.Configuration.class, DataSource.class})
@ConditionalOnProperty(prefix = "z.db", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(ZDbProperties.class)
@Import(ZDbMapperPackagesRegistrar.class)
public class ZDbAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(DataSource.class)
    public DataSource zDbDataSource(Environment environment, ZDbProperties properties) {
        return ZDbDataSourceFactory.build(environment, properties.getModule());
    }

    @Bean
    @ConditionalOnMissingBean
    public com.zifang.util.db.mapping.Configuration zDbConfiguration(
            DataSource dataSource,
            ZDbProperties properties,
            ObjectProvider<ZDbCustomizer> customizers) {
        com.zifang.util.db.mapping.Configuration configuration = new com.zifang.util.db.mapping.Configuration();
        configuration.setDataSource(dataSource);
        configuration.setMapUnderscoreToCamelCase(properties.isMapUnderscoreToCamelCase());
        configuration.setCallSettersOnNulls(properties.isCallSettersOnNulls());
        if (properties.isPaginationEnabled()) {
            configuration.addInterceptor(new PaginationInterceptor());
        }
        Set<String> packages = new LinkedHashSet<>(Arrays.asList(properties.getMapperPackages()));
        for (Class<?> mapper : ZMapperScannerRegistrar.findMapperInterfaces(packages, null)) {
            synchronized (configuration) {
                if (!configuration.isMapperRegistered(mapper)) {
                    configuration.addMapper(mapper);
                }
            }
        }
        parseMapperXml(configuration, properties.getMapperLocations());
        customizers.orderedStream().forEach(c -> c.customize(configuration));
        return configuration;
    }

    @Bean
    @ConditionalOnMissingBean
    public SqlSessionFactory zDbSqlSessionFactory(com.zifang.util.db.mapping.Configuration configuration) {
        return new DefaultSqlSessionFactory(configuration);
    }

    @Bean
    @ConditionalOnMissingBean
    public SqlSessionTemplate zDbSqlSessionTemplate(SqlSessionFactory sqlSessionFactory, ZDbProperties properties) {
        return new SqlSessionTemplate(sqlSessionFactory, properties.isAutoCommit());
    }

    @Bean
    @ConditionalOnMissingBean(PlatformTransactionManager.class)
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    @ConditionalOnMissingBean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }

    private static void parseMapperXml(com.zifang.util.db.mapping.Configuration configuration, String mapperLocations) {
        if (mapperLocations == null || mapperLocations.trim().isEmpty()) return;
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources;
        try {
            resources = resolver.getResources(mapperLocations.trim());
        } catch (IOException e) {
            throw new IllegalStateException("解析 Mapper XML 位置失败: " + mapperLocations, e);
        }
        for (Resource resource : resources) {
            if (!resource.exists() || !resource.isReadable()) continue;
            try (InputStream in = resource.getInputStream()) {
                configuration.parseMapperXml(in);
            } catch (IOException e) {
                throw new IllegalStateException("读取 Mapper XML 失败: " + resource.getDescription(), e);
            }
        }
    }
}
