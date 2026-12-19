package com.zeroone.star.ai.doc.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * <p>
 * 描述：单据人工复核请求
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Data
public class DocReviewRequest {

    @Schema(description = "是否通过：true 复核通过并入库，false 驳回", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean approved;

    @Schema(description = "复核时人工修正后的字段值（key 为字段编码，value 为字段值），未传入的字段沿用识别结果", example = "{\"freight\":\"1200\"}")
    private Map<String, String> fields;

    @Schema(description = "复核意见，驳回时必填", example = "运单号已人工核对无误")
    private String remark;

    @Schema(description = "复核人", example = "张三")
    private String reviewer;
}