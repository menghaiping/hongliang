package com.yoao.plugin.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
@ComponentScan(basePackages = {
    "com.yoao.plugin.system"
})
@MapperScan({
    "com.yoao.plugin.system.mapper"
})
public class SystemPluginAutoConfiguration {
}
