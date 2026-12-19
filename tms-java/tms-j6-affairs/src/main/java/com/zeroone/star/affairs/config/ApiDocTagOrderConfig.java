package com.zeroone.star.affairs.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Comparator;
import java.util.List;

/**
 * <p>
 * 描述：接口文档分组排序
 * </p>
 * <p>
 * 说明：接口文档中的分组（tag）顺序由 OpenAPI 文档的 {@code tags} 数组决定，
 * springdoc 默认按扫描顺序输出，与产品侧《车务管理》脑图的编排顺序不一致。
 * 这里统一按「挂车管理 → 车辆管理 → 司机管理 → 车队管理」输出，
 * 未列出的分组排在其后，保持原有相对顺序。
 * </p>
 * <p>
 * 该配置只影响文档展示，不改变任何接口行为，且仅在 affairs 服务内生效。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 01star
 * @version 1.0.0
 */
@Configuration
public class ApiDocTagOrderConfig {

    /**
     * 分组展示顺序，与脑图「车务管理」下的四个子节点一致
     */
    private static final List<String> TAG_ORDER =
            List.of("挂车管理", "车辆管理", "司机管理", "车队管理");

    @Bean
    public OpenApiCustomizer affairsTagOrderCustomizer() {
        return openApi -> sortTags(openApi);
    }

    /**
     * 按 {@link #TAG_ORDER} 重排 tags 数组。
     *
     * @param openApi springdoc 生成的文档对象
     */
    private void sortTags(OpenAPI openApi) {
        List<Tag> tags = openApi.getTags();
        if (tags == null || tags.isEmpty()) {
            return;
        }
        tags.sort(Comparator.comparingInt(tag -> {
            int index = TAG_ORDER.indexOf(tag.getName());
            return index < 0 ? Integer.MAX_VALUE : index;
        }));
    }
}
