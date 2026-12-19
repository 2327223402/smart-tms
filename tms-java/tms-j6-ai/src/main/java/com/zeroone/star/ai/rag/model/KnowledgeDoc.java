package com.zeroone.star.ai.rag.model;

/**
 * <p>
 * 描述：知识库原始文档（经 Tika 解析后的纯文本）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @param source  来源文件名，如 driver.md、core-process.pdf
 * @param title   展示标题
 * @param content 解析后的正文
 * @author 千江月
 * @version 1.0.0
 */
public record KnowledgeDoc(String source, String title, String content) {
}