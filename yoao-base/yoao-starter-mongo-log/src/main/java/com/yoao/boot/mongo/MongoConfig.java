package com.yoao.boot.mongo;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Mongo配置类。
 */
@Configuration
@EnableConfigurationProperties(MongoProperties.class)
public class MongoConfig {
}

