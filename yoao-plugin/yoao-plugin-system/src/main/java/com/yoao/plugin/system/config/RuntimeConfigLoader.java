package com.yoao.plugin.system.config;

import com.yoao.plugin.system.service.ConfigItemDomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 配置组件。
 */
@Component
public class RuntimeConfigLoader implements CommandLineRunner {

    @Autowired
    private ConfigItemDomainService configItemDomainService;

    /**
     * 处理数据。
     */
    @Override
    public void run(String... args) {
        configItemDomainService.loadHotRefreshConfigs();
    }
}
