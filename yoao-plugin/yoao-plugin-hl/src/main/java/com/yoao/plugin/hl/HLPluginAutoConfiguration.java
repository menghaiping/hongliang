package com.yoao.plugin.hl;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
@ComponentScan(basePackages = {
        "com.yoao.plugin.hl"
})
@MapperScan({
        "com.yoao.plugin.hl.mapper"
})
public class HLPluginAutoConfiguration {
}