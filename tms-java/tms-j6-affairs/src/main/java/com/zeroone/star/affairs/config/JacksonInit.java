package com.zeroone.star.affairs.config;

import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * <p>
 * 描述：Jackson 时间格式初始化
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-vehicle 迁入。车辆新增/修改接口的出参与入参都按
 * {@code yyyy-MM-dd HH:mm:ss} 处理，迁入后作为 affairs 服务的统一时间格式，
 * 与 tms-common 中声明的 {@code spring.jackson.date-format} 保持一致。
 * </p>
 * <p>
 * 注意：该配置是全局生效的，affairs 内所有接口的 LocalDateTime 输出格式统一为
 * {@code yyyy-MM-dd HH:mm:ss}；入参同时兼容 ISO 的 {@code yyyy-MM-ddTHH:mm:ss}。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 会走位的土豆雷
 * @version 1.0.0
 */
@Configuration
public class JacksonInit {

    /**
     * 入参兼容 yyyy-MM-dd HH:mm:ss 与 ISO 的 yyyy-MM-ddTHH:mm:ss
     */
    private static final DateTimeFormatter FLEXIBLE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd['T'][' ']HH:mm[:ss]");

    /**
     * 出参统一 yyyy-MM-dd HH:mm:ss
     */
    private static final DateTimeFormatter OUTPUT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer localDateTimeCustomizer() {
        return builder -> {
            builder.serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(OUTPUT_FORMATTER));
            builder.deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer(FLEXIBLE_FORMATTER));
        };
    }
}
