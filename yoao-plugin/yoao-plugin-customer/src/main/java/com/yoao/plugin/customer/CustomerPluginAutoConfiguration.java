package com.yoao.plugin.customer;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
@ComponentScan(basePackages = {
    "com.yoao.plugin.customer"
})
@MapperScan({
    "com.yoao.plugin.customer.mapper"
})
public class CustomerPluginAutoConfiguration {
}