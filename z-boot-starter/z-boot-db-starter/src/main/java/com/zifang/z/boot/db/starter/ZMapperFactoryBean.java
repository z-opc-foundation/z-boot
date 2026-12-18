package com.zifang.z.boot.db.starter;

import com.zifang.util.db.mapping.Configuration;
import com.zifang.util.db.session.SqlSession;
import org.springframework.beans.factory.FactoryBean;

/**
 * Mapper 接口 Spring Bean 工厂：自动注册接口到 Configuration 并返回代理对象。
 */
public class ZMapperFactoryBean<T> implements FactoryBean<T> {

    private Class<T> mapperInterface;
    private SqlSession sqlSession;

    public ZMapperFactoryBean() {
    }

    public ZMapperFactoryBean(Class<T> mapperInterface, SqlSession sqlSession) {
        this.mapperInterface = mapperInterface;
        this.sqlSession = sqlSession;
    }

    public void setMapperInterface(Class<T> mapperInterface) {
        this.mapperInterface = mapperInterface;
    }

    public void setSqlSession(SqlSession sqlSession) {
        this.sqlSession = sqlSession;
    }

    @Override
    public T getObject() {
        if (sqlSession == null) throw new IllegalStateException("sqlSession 未注入");
        Configuration configuration = sqlSession.getConfiguration();
        if (!configuration.isMapperRegistered(mapperInterface)) {
            synchronized (configuration) {
                if (!configuration.isMapperRegistered(mapperInterface)) {
                    configuration.addMapper(mapperInterface);
                }
            }
        }
        return sqlSession.getMapper(mapperInterface);
    }

    @Override
    public Class<?> getObjectType() {
        return mapperInterface;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }
}
