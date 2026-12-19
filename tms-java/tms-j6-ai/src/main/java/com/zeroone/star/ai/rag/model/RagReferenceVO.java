package com.zeroone.star.ai.rag.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * <p>
 * 描述：RAG 回答引用的知识切片
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @param index   引用编号（对应回答中的 [资料1] 等标记）
 * @param title   来源文档标题
 * @param source  来源文件名
 * @param content 切片原文
 * @param score   向量检索返回的得分（原样透传）
 * @author 千江月
 * @version 1.0.0
 */
public record RagReferenceVO(
        @Schema(description = "引用编号") Integer index,
        @Schema(description = "来源文档标题") String title,
        @Schema(description = "来源文件名") String source,
        @Schema(description = "切片原文") String content,
        @Schema(description = "检索得分") Double score
) {
}