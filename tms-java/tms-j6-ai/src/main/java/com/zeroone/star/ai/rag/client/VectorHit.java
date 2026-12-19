package com.zeroone.star.ai.rag.client;

/**
 * <p>
 * 描述：DashVector 向量检索命中结果
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @param id         向量文档主键
 * @param content    切片文本
 * @param source     来源文档文件名
 * @param title      来源文档标题
 * @param chunkIndex 切片序号
 * @param score      检索得分（DashVector 原样返回）
 * @author 千江月
 * @version 1.0.0
 */
public record VectorHit(String id, String content, String source, String title, Integer chunkIndex, double score) {
}