package com.zeroone.star.ai.doc.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 描述：单据单个字段的识别结果（字段值 + 置信度）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocFieldResult {

    @Schema(description = "字段值，空字符串表示未识别到", example = "YD20261219001")
    private String value;

    @Schema(description = "字段置信度，取值 0~1", example = "0.97")
    private Double confidence;

    public static DocFieldResult of(String value, Double confidence) {
        return new DocFieldResult(value, confidence);
    }
}