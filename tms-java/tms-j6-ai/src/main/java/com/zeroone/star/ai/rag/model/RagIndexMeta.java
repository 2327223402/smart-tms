package com.zeroone.star.ai.rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 描述：知识库索引元数据（记录最近一次重建的结果）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RagIndexMeta {

    /** DashVector Collection 名称 */
    private String collection;

    /** 向量化模型 */
    private String embeddingModel;

    /** 向量维度 */
    private Integer dimension;

    /** 最近一次重建时间 */
    private String rebuiltAt;

    /** 文档数量 */
    private int documentCount;

    /** 切片数量 */
    private int chunkCount;

    /** 文档明细 */
    @Builder.Default
    private List<DocSummary> documents = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocSummary {
        /** 来源文件名 */
        private String source;
        /** 展示标题 */
        private String title;
        /** 切片数量 */
        private int chunks;
    }
}