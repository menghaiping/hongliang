package com.yoao.boot.config;

import com.yoao.boot.datasource.DynamicDataSource;
import com.yoao.boot.datasource.DynamicDataSourceProperties;
import com.zaxxer.hikari.HikariDataSource;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * 数据源配置类。
 */
@Configuration
@EnableConfigurationProperties(DynamicDataSourceProperties.class)
public class DynamicDataSourceConfig {

    /**
     * 处理数据。
     */
    @Bean
    @Primary
    public DataSource dataSource(DynamicDataSourceProperties properties) {
        Assert.notEmpty(properties.getDatasource(), "At least one datasource must be configured");
        Assert.isTrue(properties.getDatasource().containsKey(properties.getPrimary()), "Primary datasource must exist");

        Map<Object, Object> targets = new LinkedHashMap<Object, Object>();
        for (Map.Entry<String, DynamicDataSourceProperties.Item> entry : properties.getDatasource().entrySet()) {
            targets.put(entry.getKey(), createDataSource(entry.getKey(), entry.getValue()));
        }

        DynamicDataSource dynamicDataSource = new DynamicDataSource(properties.getPrimary());
        dynamicDataSource.setTargetDataSources(targets);
        dynamicDataSource.setDefaultTargetDataSource(targets.get(properties.getPrimary()));
        dynamicDataSource.afterPropertiesSet();
        return dynamicDataSource;
    }

    /**
     * 创建数据源。
     */
    private DataSource createDataSource(String name, DynamicDataSourceProperties.Item item) {
        Assert.isTrue(StringUtils.hasText(item.getUrl()), "Datasource url must not be empty: " + name);
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setPoolName("yoao-" + name);
        dataSource.setDriverClassName(item.getDriverClassName());
        dataSource.setJdbcUrl(item.getUrl());
        dataSource.setUsername(item.getUsername());
        dataSource.setPassword(item.getPassword());
        dataSource.setMaximumPoolSize(item.getMaximumPoolSize());
        dataSource.setMinimumIdle(item.getMinimumIdle());
        dataSource.setConnectionTimeout(item.getConnectionTimeout());
        dataSource.setIdleTimeout(item.getIdleTimeout());
        dataSource.setMaxLifetime(item.getMaxLifetime());
        dataSource.setInitializationFailTimeout(-1);
        return dataSource;
    }
}
