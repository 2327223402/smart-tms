package com.zeroone.star.ai.rag.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 描述：RAG 知识库问答请求
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Data
public class RagAskRequest {

    @Schema(description = "用户问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "新增司机后默认是什么审核状态？")
    private String question;

    @Schema(description = "召回切片数量，为空时使用默认 topK", example = "4")
    private Integer topK;
}