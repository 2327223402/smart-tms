package com.zeroone.star.ai.rag.controller;

import com.zeroone.star.ai.config.TmsAiProperties;
import com.zeroone.star.ai.rag.model.RagAnswerVO;
import com.zeroone.star.ai.rag.model.RagAskRequest;
import com.zeroone.star.ai.rag.model.RagIndexMeta;
import com.zeroone.star.ai.rag.service.RagIndexService;
import com.zeroone.star.ai.rag.service.RagQaService;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <p>
 * 描述：RAG 知识库问答接口（知识库重建 / 状态查询 / 检索问答）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/rag")
@Tag(name = "AiRag", description = "RAG 知识库问答")
public class RagController {

    private final RagIndexService ragIndexService;
    private final RagQaService ragQaService;
    private final TmsAiProperties properties;

    public RagController(RagIndexService ragIndexService,
                         RagQaService ragQaService,
                         TmsAiProperties properties) {
        this.ragIndexService = ragIndexService;
        this.ragQaService = ragQaService;
        this.properties = properties;
    }

    @PostMapping("/rebuild")
    @Operation(summary = "重建知识库索引", description = "重新解析知识库文档 → 切片 → 向量化 → 写入 DashVector（会重建整个 Collection）")
    public JsonVO<RagIndexMeta> rebuild() {
        try {
            return JsonVO.success(ragIndexService.rebuild());
        } catch (Exception e) {
            log.error("重建知识库索引失败：{}", e.getMessage(), e);
            return JsonVO.fail(userMessage(e, "重建知识库索引失败"));
        }
    }

    @GetMapping("/status")
    @Operation(summary = "查询知识库状态", description = "返回向量库配置、切片参数与最近一次重建的元数据")
    public JsonVO<Map<String, Object>> status() {
        Map<String, Object> data = new LinkedHashMap<>();
        TmsAiProperties.Rag rag = properties.getRag();
        TmsAiProperties.DashVector dv = properties.getDashvector();
        TmsAiProperties.DashScope ds = properties.getDashscope();
        data.put("collection", dv.getCollection());
        data.put("endpoint", dv.getEndpoint());
        data.put("embeddingModel", ds.getEmbeddingModel());
        data.put("chatModel", ds.getChatModel());
        data.put("dimension", ds.getEmbeddingDimension());
        data.put("chunkSize", rag.getChunkSize());
        data.put("chunkOverlap", rag.getChunkOverlap());
        data.put("topK", rag.getTopK());
        data.put("index", ragIndexService.currentMeta());
        return JsonVO.success(data);
    }

    @PostMapping("/ask")
    @Operation(summary = "知识库问答", description = "基于私有知识库进行检索增强问答，返回回答与引用切片")
    public JsonVO<RagAnswerVO> ask(@RequestBody RagAskRequest request) {
        try {
            if (request == null) {
                return JsonVO.fail("请求体不能为空");
            }
            return JsonVO.success(ragQaService.ask(request.getQuestion(), request.getTopK()));
        } catch (Exception e) {
            log.error("知识库问答失败：{}", e.getMessage(), e);
            return JsonVO.fail(userMessage(e, "知识库问答失败"));
        }
    }

    private static String userMessage(Exception e, String fallback) {
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            return e.getMessage();
        }
        return fallback + "：" + e.getMessage();
    }
}