package com.zeroone.star.ai.rag.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * <p>
 * 描述：RAG 知识库问答响应
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @param answer     模型生成的回答
 * @param references 回答引用的知识切片
 * @author 千江月
 * @version 1.0.0
 */
public record RagAnswerVO(
        @Schema(description = "模型回答") String answer,
        @Schema(description = "引用的知识切片列表") List<RagReferenceVO> references
) {
}