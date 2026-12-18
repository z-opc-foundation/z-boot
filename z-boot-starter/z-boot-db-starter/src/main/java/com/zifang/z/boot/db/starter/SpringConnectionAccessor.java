package com.zifang.z.boot.db.starter;

import com.zifang.util.db.session.ConnectionAccessor;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Spring 事务感知连接访问器：
 * - Spring 事务同步激活且数据源已绑定连接时，复用 DataSourceUtils 返回的事务连接，
 *   commit/rollback 由 Spring 事务管理器负责，这里不提交不关闭；
 * - 无事务时按 autoCommit 开关借用/释放独立连接。
 */
public class SpringConnectionAccessor implements ConnectionAccessor {

    private final DataSource dataSource;
    private final boolean autoCommit;
    private Connection connection;
    private boolean transactional;

    public SpringConnectionAccessor(DataSource dataSource, boolean autoCommit) {
        this.dataSource = dataSource;
        this.autoCommit = autoCommit;
    }

    private boolean hasBoundTransaction() {
        return TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.hasResource(dataSource);
    }

    @Override
    public Connection getConnection() throws SQLException {
        if (connection != null) return connection;
        transactional = hasBoundTransaction();
        Connection conn = DataSourceUtils.getConnection(dataSource);
        if (!transactional) {
            if (conn.getAutoCommit() != autoCommit) conn.setAutoCommit(autoCommit);
        }
        connection = conn;
        return connection;
    }

    @Override
    public void commit() throws SQLException {
        if (connection != null && !transactional && !connection.getAutoCommit()) {
            connection.commit();
        }
    }

    @Override
    public void rollback() throws SQLException {
        if (connection != null && !transactional && !connection.getAutoCommit()) {
            connection.rollback();
        }
    }

    @Override
    public void close() {
        if (connection != null) {
            Connection conn = connection;
            connection = null;
            DataSourceUtils.releaseConnection(conn, dataSource);
        }
    }

    @Override
    public boolean isAutoCommit() {
        return !transactional && autoCommit;
    }
}
