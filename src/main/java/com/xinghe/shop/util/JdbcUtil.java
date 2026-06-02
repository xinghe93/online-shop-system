package com.xinghe.shop.util;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class JdbcUtil {
    private static DataSource dataSource;
    private static AutoCloseable closeableDataSource;

    private JdbcUtil() {
    }

    public static void init(DataSource source) {
        dataSource = source;
        closeableDataSource = source instanceof AutoCloseable closeable ? closeable : null;
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("数据库连接池未初始化");
        }
        return dataSource.getConnection();
    }

    public static void release(Connection connection) {
        closeQuietly(connection);
    }

    public static void closePool() {
        closeQuietly(closeableDataSource);
        closeableDataSource = null;
        dataSource = null;
    }

    public static void close(ResultSet resultSet, Statement statement, Connection connection) {
        closeQuietly(resultSet);
        closeQuietly(statement);
        release(connection);
    }

    private static void closeQuietly(AutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception ignored) {
        }
    }
}
