package com.zeroone.star.ai.rag.client;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.embedding.text.DashScopeEmbeddingModel;
import com.alibaba.cloud.ai.dashscope.embedding.text.DashScopeEmbeddingOptions;
import com.zeroone.star.ai.config.TmsAiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * <p>
 * 描述：RAG 链路的 Spring AI 模型客户端，基于 Spring AI Alibaba 的 DashScope 模型完成文本向量化与回答生成
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@Component
public class RagModelClient {

    /**
     * 单次向量化请求的最大文本条数（DashScope 批量上限为 10）
     */
    private static final int EMBED_BATCH_SIZE = 10;

    private final TmsAiProperties properties;
    private final DashScopeEmbeddingModel embeddingModel;
    private final ChatClient chatClient;

    public RagModelClient(TmsAiProperties properties,
                          DashScopeEmbeddingModel embeddingModel,
                          DashScopeChatModel chatModel) {
        this.properties = properties;
        this.embeddingModel = embeddingModel;
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    /**
     * 文本向量化，自动分批调用并保持返回顺序与入参一致
     *
     * @param texts    待向量化文本
     * @param textType DashScope 文本类型：document（入库文档）/ query（检索问题）
     * @return 与 texts 顺序一致的向量列表
     */
    public List<float[]> embed(List<String> texts, String textType) {
        if (texts == null || texts.isEmpty()) {
            return List.of();
        }
        List<float[]> vectors = new ArrayList<>(texts.size());
        for (int i = 0; i < texts.size(); i += EMBED_BATCH_SIZE) {
            List<String> batch = texts.subList(i, Math.min(i + EMBED_BATCH_SIZE, texts.size()));
            vectors.addAll(embedBatch(batch, textType));
        }
        return vectors;
    }

    private List<float[]> embedBatch(List<String> texts, String textType) {
        TmsAiProperties.DashScope ds = properties.getDashscope();
        DashScopeEmbeddingOptions options = DashScopeEmbeddingOptions.builder()
                .model(ds.getEmbeddingModel())
                .dimensions(ds.getEmbeddingDimension())
                .textType(textType)
                .build();
        try {
            EmbeddingResponse response = embeddingModel.call(new EmbeddingRequest(texts, options));
            List<Embedding> results = new ArrayList<>(response.getResults());
            results.sort(Comparator.comparingInt(e -> e.getIndex() == null ? 0 : e.getIndex()));

            List<float[]> vectors = new ArrayList<>(results.size());
            for (Embedding result : results) {
                float[] vector = result.getOutput();
                if (vector == null || vector.length != ds.getEmbeddingDimension()) {
                    int actual = vector == null ? 0 : vector.length;
                    throw new IllegalStateException("DashScope 向量化维度不一致：期望 "
                            + ds.getEmbeddingDimension() + "，实际 " + actual);
                }
                vectors.add(vector);
            }
            if (vectors.size() != texts.size()) {
                throw new IllegalStateException("DashScope 向量化返回条数不一致：期望 " + texts.size() + "，实际 " + vectors.size());
            }
            return vectors;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("DashScope 向量化调用失败：" + e.getMessage(), e);
        }
    }

    /**
     * 通用对话生成，使用 Spring AI ChatClient 调用 DashScope 模型
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @return 模型回答文本
     */
    public String chat(String systemPrompt, String userPrompt) {
        TmsAiProperties.DashScope ds = properties.getDashscope();
        DashScopeChatOptions options = DashScopeChatOptions.builder()
                .model(ds.getChatModel())
                .temperature(0.3)
                // 全局多模态开关供智能体视觉场景使用，RAG 文本问答走文本生成接口
                .multiModel(false)
                .build();
        try {
            String content = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .options(options)
                    .call()
                    .content();
            if (!StringUtils.hasText(content)) {
                throw new IllegalStateException("DashScope 对话返回为空");
            }
            return content.trim();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("DashScope 对话调用失败：" + e.getMessage(), e);
        }
    }
}