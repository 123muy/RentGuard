package com.rentguard.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson 序列化配置
 * 解决前端 JavaScript 丢失 Long 类型精度的问题（雪花算法ID超过 JS MAX_SAFE_INTEGER）
 * 将所有 Long 类型字段序列化为字符串，确保前后端 ID 一致
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonLongToStringCustomizer() {
        return builder -> {
            builder.serializerByType(Long.class, ToStringSerializer.instance);
//            builder.serializerByType(long.class, ToStringSerializer.instance);
        };
    }
}
