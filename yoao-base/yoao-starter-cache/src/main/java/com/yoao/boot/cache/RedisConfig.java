package com.yoao.boot.cache;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置类。
 */
@Configuration
@EnableConfigurationProperties(RedisProperties.class)
public class RedisConfig {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATETIME_MS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /**
     * RedisTemplate Bean。
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory, ObjectMapper objectMapper) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<String, Object>();
        redisTemplate.setConnectionFactory(connectionFactory);

        ObjectMapper redisObjectMapper = redisObjectMapper(objectMapper);
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(redisObjectMapper);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(stringSerializer);
        redisTemplate.setHashKeySerializer(stringSerializer);
        redisTemplate.setValueSerializer(jsonSerializer);
        redisTemplate.setHashValueSerializer(jsonSerializer);
        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

    /**
     * Redis 专用 ObjectMapper。
     * 保留全局 ObjectMapper 的时间等配置，同时写入类型信息，避免 Object 反序列化成 LinkedHashMap。
     */
    private ObjectMapper redisObjectMapper(ObjectMapper objectMapper) {
        ObjectMapper redisObjectMapper = objectMapper.copy();
        SimpleModule timeModule = new SimpleModule();
        timeModule.addDeserializer(LocalDateTime.class, new FlexibleLocalDateTimeDeserializer());
        redisObjectMapper.registerModule(timeModule);
        PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
            .allowIfSubType("com.yoao.")
            .allowIfSubType("java.util.")
            .build();
        redisObjectMapper.activateDefaultTyping(typeValidator, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        return redisObjectMapper;
    }

    /**
     * 运行时热刷新配置 Redis 存储。
     */
    @Bean
    public RuntimeConfigStore runtimeConfigStore(RedisTemplate<String, Object> redisTemplate,
                                                 RedisProperties redisProperties) {
        return new RuntimeConfigStore(redisTemplate, redisProperties);
    }

    /**
     * 运行时属性源管理器。
     * 统一把 Redis 中的热刷新配置挂到 Spring Environment，供各系统复用。
     */
    @Bean
    public RuntimePropertySourceManager runtimePropertySourceManager(ConfigurableEnvironment environment,
                                                                    RuntimeConfigStore runtimeConfigStore) {
        return new RuntimePropertySourceManager(environment, runtimeConfigStore);
    }

    /**
     * 兼容 Redis 中多种 LocalDateTime 字符串格式。
     */
    static class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

        @Override
        public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            String text = parser.getValueAsString();
            if (text == null || text.trim().isEmpty()) {
                return null;
            }

            String value = text.trim();
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException ignored) {
                // try legacy formats below
            }

            try {
                return LocalDateTime.parse(value, DATETIME_MS_FORMATTER);
            } catch (DateTimeParseException ignored) {
                // try next format
            }

            return LocalDateTime.parse(value, DATETIME_FORMATTER);
        }
    }
}
