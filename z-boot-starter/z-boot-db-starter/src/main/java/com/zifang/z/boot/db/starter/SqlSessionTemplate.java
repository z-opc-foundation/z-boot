package com.zifang.z.boot.db.starter;

import com.zifang.util.db.mapping.Configuration;
import com.zifang.util.db.session.ConnectionAccessor;
import com.zifang.util.db.session.MapperProxy;
import com.zifang.util.db.session.RowBounds;
import com.zifang.util.db.session.SqlSession;
import com.zifang.util.db.session.SqlSessionFactory;

import javax.sql.DataSource;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 线程安全的 Spring 集成 SqlSession（对标 mybatis-spring SqlSessionTemplate）：
 * 每次操作通过 SpringConnectionAccessor 获取当前事务绑定连接或独立自动提交连接，
 * 维护单一实例即可被所有线程与 Mapper 代理共享；commit/rollback/close 交给 Spring 事务管理。
 */
public class SqlSessionTemplate implements SqlSession {

    private final SqlSessionFactory sessionFactory;
    private final Configuration configuration;
    private final DataSource dataSource;
    private final boolean autoCommit;
    private final Map<Class<?>, Object> mapperCache = new ConcurrentHashMap<>();

    public SqlSessionTemplate(SqlSessionFactory sessionFactory, boolean autoCommit) {
        this.sessionFactory = sessionFactory;
        this.configuration = sessionFactory.getConfiguration();
        this.dataSource = configuration.getDataSource();
        this.autoCommit = autoCommit;
    }

    private interface SessionCallback<T> {
        T doInSession(SqlSession session);
    }

    private <T> T execute(SessionCallback<T> callback) {
        try (SqlSession session = sessionFactory.openSession(new SpringConnectionAccessor(dataSource, autoCommit))) {
            return callback.doInSession(session);
        }
    }

    @Override
    public <T> T selectOne(String statement) {
        return execute(s -> s.selectOne(statement));
    }

    @Override
    public <T> T selectOne(String statement, Object parameter) {
        return execute(s -> s.selectOne(statement, parameter));
    }

    @Override
    public <E> List<E> selectList(String statement) {
        return execute(s -> s.selectList(statement));
    }

    @Override
    public <E> List<E> selectList(String statement, Object parameter) {
        return execute(s -> s.selectList(statement, parameter));
    }

    @Override
    public <E> List<E> selectList(String statement, Object parameter, RowBounds rowBounds) {
        return execute(s -> s.selectList(statement, parameter, rowBounds));
    }

    @Override
    public <K, V> Map<K, V> selectMap(String statement, Object parameter, String mapKey) {
        return execute(s -> s.selectMap(statement, parameter, mapKey));
    }

    @Override
    public int insert(String statement) {
        return execute(s -> s.insert(statement));
    }

    @Override
    public int insert(String statement, Object parameter) {
        return execute(s -> s.insert(statement, parameter));
    }

    @Override
    public int update(String statement) {
        return execute(s -> s.update(statement));
    }

    @Override
    public int update(String statement, Object parameter) {
        return execute(s -> s.update(statement, parameter));
    }

    @Override
    public int delete(String statement) {
        return execute(s -> s.delete(statement));
    }

    @Override
    public int delete(String statement, Object parameter) {
        return execute(s -> s.delete(statement, parameter));
    }

    @Override
    public void commit() {
        // 由 Spring 事务管理器提交
    }

    @Override
    public void commit(boolean force) {
        // 由 Spring 事务管理器提交
    }

    @Override
    public void rollback() {
        // 由 Spring 事务管理器回滚
    }

    @Override
    public void rollback(boolean force) {
        // 由 Spring 事务管理器回滚
    }

    @Override
    public <T> T getMapper(Class<T> type) {
        if (!configuration.isMapperRegistered(type)) {
            synchronized (configuration) {
                if (!configuration.isMapperRegistered(type)) {
                    configuration.addMapper(type);
                }
            }
        }
        @SuppressWarnings("unchecked")
        T mapper = (T) mapperCache.computeIfAbsent(type, k -> Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[]{type}, new MapperProxy(this, type)));
        return mapper;
    }

    @Override
    public Connection getConnection() {
        try {
            return new SpringConnectionAccessor(dataSource, autoCommit).getConnection();
        } catch (Exception e) {
            throw new com.zifang.util.db.session.PersistenceException("获取连接失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Configuration getConfiguration() {
        return configuration;
    }

    @Override
    public ConnectionAccessor getConnectionAccessor() {
        return new SpringConnectionAccessor(dataSource, autoCommit);
    }

    @Override
    public void close() {
        // 模板单例，不关闭
    }
}
