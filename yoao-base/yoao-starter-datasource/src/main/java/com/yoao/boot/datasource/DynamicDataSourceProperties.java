package com.yoao.boot.datasource;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 数据源配置属性。
 */
@Data
@ConfigurationProperties(prefix = "app.datasource.dynamic")
public class DynamicDataSourceProperties {

    /**
     * 主要。
     */
    private String primary = DataSourceConstants.MASTER;

    /**
     * 数据源。
     */
    private Map<String, Item> datasource = new LinkedHashMap<String, Item>();

    /**
     * 项组件。
     */
    @Data
    public static class Item {

        /**
         * 驱动类名。
         */
        private String driverClassName = "org.postgresql.Driver";
        /**
         * URL。
         */
        private String url;
        /**
         * 用户名。
         */
        private String username;
        /**
         * 密码。
         */
        private String password;
        /**
         * 最大连接池大小。
         */
        private Integer maximumPoolSize = 10;
        /**
         * 最小空闲连接数。
         */
        private Integer minimumIdle = 2;
        /**
         * 连接超时时间。
         */
        private Long connectionTimeout = 30000L;
        /**
         * 空闲超时时间。
         */
        private Long idleTimeout = 600000L;
        /**
         * 最大生命周期。
         */
        private Long maxLifetime = 1800000L;
    }
}

