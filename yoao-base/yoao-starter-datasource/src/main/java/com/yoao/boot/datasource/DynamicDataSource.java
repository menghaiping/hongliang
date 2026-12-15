package com.yoao.boot.datasource;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * 数据源组件。
 */
public class DynamicDataSource extends AbstractRoutingDataSource {

    private final String primary;

    public DynamicDataSource(String primary) {
        this.primary = primary;
    }

    /**
     * 处理当前lookup键。
     */
    @Override
    protected Object determineCurrentLookupKey() {
        String current = DataSourceContextHolder.peek();
        return current == null ? primary : current;
    }
}

