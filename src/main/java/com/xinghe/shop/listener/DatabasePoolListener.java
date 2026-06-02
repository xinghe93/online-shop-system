package com.xinghe.shop.listener;

import com.alibaba.druid.pool.DruidDataSource;
import com.xinghe.shop.util.JdbcUtil;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabasePoolListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        Properties properties = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (inputStream == null) {
                throw new IllegalStateException("未找到 db.properties");
            }
            properties.load(inputStream);
            DruidDataSource dataSource = createDataSource(properties);
            JdbcUtil.init(dataSource);
            context.log("Druid 数据库连接池初始化成功");
        } catch (IOException | RuntimeException | java.sql.SQLException e) {
            context.log("数据库连接池初始化失败", e);
            throw new IllegalStateException("数据库连接池初始化失败", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JdbcUtil.closePool();
        event.getServletContext().log("数据库连接池已关闭");
    }

    private DruidDataSource createDataSource(Properties properties) throws java.sql.SQLException {
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setDriverClassName(properties.getProperty("db.driver"));
        dataSource.setUrl(properties.getProperty("db.url"));
        dataSource.setUsername(properties.getProperty("db.username"));
        dataSource.setPassword(properties.getProperty("db.password"));
        dataSource.setInitialSize(getInt(properties, "db.pool.initialSize", 5));
        dataSource.setMinIdle(getInt(properties, "db.pool.minIdle", 3));
        dataSource.setMaxActive(getInt(properties, "db.pool.maxActive", 20));
        dataSource.setMaxWait(getLong(properties, "db.pool.maxWait", 10000L));
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        dataSource.init();
        return dataSource;
    }

    private int getInt(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    private long getLong(Properties properties, String key, long defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Long.parseLong(value);
    }
}
