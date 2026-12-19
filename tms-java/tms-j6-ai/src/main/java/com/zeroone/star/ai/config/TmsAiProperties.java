package com.zeroone.star.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * <p>
 * 描述：AI 模块扩展能力配置（RAG 知识库问答 + 单据 OCR 识别）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "tms.ai")
public class TmsAiProperties {

    /**
     * DashScope 原生接口配置
     */
    private DashScope dashscope = new DashScope();

    /**
     * DashVector 向量数据库配置
     */
    private DashVector dashvector = new DashVector();

    /**
     * RAG 检索参数
     */
    private Rag rag = new Rag();

    /**
     * 单据识别参数
     */
    private Doc doc = new Doc();

    @Data
    public static class DashScope {
        /** 服务地址 */
        private String baseUrl = "https://dashscope.aliyuncs.com";
        /** 百炼 API Key，仅从环境变量注入 */
        private String apiKey;
        /** 文本向量化模型 */
        private String embeddingModel = "text-embedding-v4";
        /** 向量维度，需与 DashVector Collection 维度一致 */
        private Integer embeddingDimension = 1024;
        /** 问答生成模型 */
        private String chatModel = "qwen-plus";
        /** 多模态 OCR 模型 */
        private String ocrModel = "qwen-vl-ocr";
    }

    @Data
    public static class DashVector {
        /** Cluster 外网 Endpoint */
        private String endpoint;
        /** DashVector API Key */
        private String apiKey;
        /** 知识库 Collection 名称 */
        private String collection = "tms_knowledge";
    }

    @Data
    public static class Rag {
        /** 知识库文档位置，支持 classpath: 与 file: 前缀 */
        private String knowledgeLocation = "classpath:knowledge/";
        /** 单个切片最大字符数 */
        private int chunkSize = 500;
        /** 相邻切片重叠字符数 */
        private int chunkOverlap = 80;
        /** 默认召回条数 */
        private int topK = 4;
        /** 最低相似度阈值（预留，默认不过滤） */
        private double minScore = 0.0;
    }

    @Data
    public static class Doc {
        /** 单据图片上传目录 */
        private String uploadDir = "./uploads/ai-doc";
        /** 置信度阈值：低于该值自动转人工复核 */
        private double confidenceThreshold = 0.85;
    }
}