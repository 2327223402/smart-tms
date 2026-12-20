package com.zeroone.star.ai.rag.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroone.star.ai.config.TmsAiProperties;
import com.zeroone.star.ai.rag.client.RagModelClient;
import com.zeroone.star.ai.rag.client.DashVectorClient;
import com.zeroone.star.ai.rag.model.KnowledgeDoc;
import com.zeroone.star.ai.rag.model.RagIndexMeta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 描述：知识库索引服务，负责「文档解析 → 切片 → Spring AI 向量化 → DashVector 入库」的完整重建流程
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@Service
public class RagIndexService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String META_FILE_NAME = "rag-index-meta.json";

    private final TmsAiProperties properties;
    private final RagModelClient ragModelClient;
    private final DashVectorClient dashVectorClient;
    private final KnowledgeLoader knowledgeLoader;
    private final TextChunker textChunker;
    private final ObjectMapper objectMapper;

    /**
     * 最近一次重建的元数据（内存缓存，同时持久化到本地文件）
     */
    private volatile RagIndexMeta meta;

    public RagIndexService(TmsAiProperties properties,
                           RagModelClient ragModelClient,
                           DashVectorClient dashVectorClient,
                           KnowledgeLoader knowledgeLoader,
                           TextChunker textChunker,
                           ObjectMapper objectMapper) {
        this.properties = properties;
        this.ragModelClient = ragModelClient;
        this.dashVectorClient = dashVectorClient;
        this.knowledgeLoader = knowledgeLoader;
        this.textChunker = textChunker;
        this.objectMapper = objectMapper;
    }

    /**
     * 重建知识库索引：加载文档 → 切片 → 批量向量化 → 重建 Collection → 写入向量文档
     *
     * @return 本次重建的元数据
     */
    public synchronized RagIndexMeta rebuild() {
        long start = System.currentTimeMillis();
        List<KnowledgeDoc> docs = knowledgeLoader.loadAll();
        if (docs.isEmpty()) {
            throw new IllegalStateException("未在 " + properties.getRag().getKnowledgeLocation() + " 找到任何可解析的知识库文档");
        }

        int chunkSize = properties.getRag().getChunkSize();
        int overlap = properties.getRag().getChunkOverlap();
        List<Chunk> chunks = new ArrayList<>();
        List<RagIndexMeta.DocSummary> summaries = new ArrayList<>();
        for (KnowledgeDoc doc : docs) {
            String baseName = baseName(doc.source());
            List<String> parts = textChunker.split(doc.content(), chunkSize, overlap);
            for (int i = 0; i < parts.size(); i++) {
                chunks.add(new Chunk(baseName + "-" + i, doc, i, parts.get(i)));
            }
            summaries.add(new RagIndexMeta.DocSummary(doc.source(), doc.title(), parts.size()));
        }
        if (chunks.isEmpty()) {
            throw new IllegalStateException("知识库文档切片结果为空，无法建立索引");
        }

        // 一次性批量向量化全部切片
        List<String> texts = chunks.stream().map(Chunk::content).toList();
        List<float[]> vectors = ragModelClient.embed(texts, "document");

        // 重建 Collection 并写入向量
        long readyCost = dashVectorClient.recreateCollection();
        List<Map<String, Object>> vectorDocs = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            Chunk chunk = chunks.get(i);
            Map<String, Object> fields = new LinkedHashMap<>();
            fields.put("content", chunk.content());
            fields.put("source", chunk.doc().source());
            fields.put("title", chunk.doc().title());
            fields.put("chunk_index", chunk.index());

            Map<String, Object> doc = new LinkedHashMap<>();
            doc.put("id", chunk.id());
            doc.put("vector", vectors.get(i));
            doc.put("fields", fields);
            vectorDocs.add(doc);
        }
        dashVectorClient.upsert(vectorDocs);

        TmsAiProperties.DashScope ds = properties.getDashscope();
        RagIndexMeta newMeta = RagIndexMeta.builder()
                .collection(properties.getDashvector().getCollection())
                .embeddingModel(ds.getEmbeddingModel())
                .dimension(ds.getEmbeddingDimension())
                .rebuiltAt(LocalDateTime.now().format(TIME_FORMATTER))
                .documentCount(docs.size())
                .chunkCount(chunks.size())
                .documents(summaries)
                .build();
        saveMeta(newMeta);
        this.meta = newMeta;
        long cost = System.currentTimeMillis() - start;
        log.info("知识库重建完成：文档 {} 篇，切片 {} 个，Collection 就绪耗时 {} ms，总耗时 {} ms",
                docs.size(), chunks.size(), readyCost, cost);
        return newMeta;
    }

    /**
     * 查询当前知识库索引元数据（内存无缓存时尝试从本地文件恢复）
     */
    public RagIndexMeta currentMeta() {
        if (meta != null) {
            return meta;
        }
        Path file = metaFile();
        if (Files.exists(file)) {
            try {
                meta = objectMapper.readValue(file.toFile(), RagIndexMeta.class);
                return meta;
            } catch (Exception e) {
                log.warn("读取知识库索引元数据失败：{}", e.getMessage());
            }
        }
        return null;
    }

    private Path metaFile() {
        Path dir = Paths.get(properties.getDoc().getUploadDir()).toAbsolutePath().normalize();
        return dir.resolve(META_FILE_NAME);
    }

    private void saveMeta(RagIndexMeta newMeta) {
        Path file = metaFile();
        try {
            Files.createDirectories(file.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), newMeta);
        } catch (Exception e) {
            log.warn("保存知识库索引元数据失败（不影响检索）：{}", e.getMessage());
        }
    }

    private static String baseName(String filename) {
        int idx = filename.lastIndexOf('.');
        String base = idx > 0 ? filename.substring(0, idx) : filename;
        return base.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    /**
     * 待写入 DashVector 的切片
     */
    private record Chunk(String id, KnowledgeDoc doc, int index, String content) {
    }
}