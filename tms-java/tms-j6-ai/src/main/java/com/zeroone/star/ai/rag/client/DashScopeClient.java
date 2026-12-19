package com.zeroone.star.ai.rag.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroone.star.ai.config.TmsAiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 描述：DashScope（阿里云百炼）客户端，封装 RAG 所需的文本向量化、问答生成与多模态 OCR 三类能力
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@Component
public class DashScopeClient {

    /**
     * 单次向量化请求的最大文本条数（DashScope 批量上限为 10）
     */
    private static final int EMBED_BATCH_SIZE = 10;

    private final TmsAiProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public DashScopeClient(TmsAiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(15_000);
        factory.setReadTimeout(120_000);
        this.restClient = RestClient.builder()
                .baseUrl(properties.getDashscope().getBaseUrl())
                .requestFactory(factory)
                .build();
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
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", ds.getEmbeddingModel());
        body.put("input", Map.of("texts", texts));
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("dimension", ds.getEmbeddingDimension());
        params.put("text_type", textType);
        body.put("parameters", params);

        JsonNode resp = post("/api/v1/services/embeddings/text-embedding/text-embedding", body);
        String code = resp.path("code").asText("");
        if (StringUtils.hasText(code)) {
            throw new IllegalStateException("DashScope 向量化失败：" + resp.path("message").asText());
        }
        List<JsonNode> nodes = new ArrayList<>();
        resp.path("output").path("embeddings").forEach(nodes::add);
        nodes.sort(Comparator.comparingInt(n -> n.path("text_index").asInt(0)));

        List<float[]> vectors = new ArrayList<>(nodes.size());
        for (JsonNode node : nodes) {
            JsonNode arr = node.path("embedding");
            float[] vector = new float[arr.size()];
            for (int i = 0; i < vector.length; i++) {
                vector[i] = (float) arr.get(i).asDouble();
            }
            vectors.add(vector);
        }
        if (vectors.size() != texts.size()) {
            throw new IllegalStateException("DashScope 向量化返回条数不一致：期望 " + texts.size() + "，实际 " + vectors.size());
        }
        return vectors;
    }

    /**
     * 通用对话生成（OpenAI 兼容模式）
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @return 模型回答文本
     */
    public String chat(String systemPrompt, String userPrompt) {
        TmsAiProperties.DashScope ds = properties.getDashscope();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", ds.getChatModel());
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));
        body.put("messages", messages);
        body.put("temperature", 0.3);

        JsonNode resp = post("/compatible-mode/v1/chat/completions", body);
        if (resp.hasNonNull("error")) {
            throw new IllegalStateException("DashScope 对话失败：" + resp.path("error").path("message").asText());
        }
        String content = resp.path("choices").path(0).path("message").path("content").asText("");
        if (!StringUtils.hasText(content)) {
            throw new IllegalStateException("DashScope 对话返回为空");
        }
        return content.trim();
    }

    /**
     * 多模态 OCR：将图片字节转为 data URL 调用视觉模型，返回识别出的文字
     *
     * @param imageBytes 图片内容
     * @param mimeType   图片 MIME 类型，如 image/png
     * @param prompt     识别提示词
     * @return 识别文本
     */
    public String ocr(byte[] imageBytes, String mimeType, String prompt) {
        TmsAiProperties.DashScope ds = properties.getDashscope();
        String dataUrl = "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(imageBytes);

        List<Map<String, Object>> content = new ArrayList<>();
        content.add(Map.of("image", dataUrl));
        content.add(Map.of("text", prompt));
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("messages", List.of(Map.of("role", "user", "content", content)));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", ds.getOcrModel());
        body.put("input", input);
        // qwen-vl-ocr 必须指定 ocr_options.task=text_recognition 才会输出识别文本，否则只返回坐标
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("temperature", 0.01);
        parameters.put("ocr_options", Map.of("task", "text_recognition", "language", "zh"));
        body.put("parameters", parameters);

        JsonNode resp = post("/api/v1/services/aigc/multimodal-generation/generation", body);
        String code = resp.path("code").asText("");
        if (StringUtils.hasText(code)) {
            throw new IllegalStateException("DashScope OCR 失败：" + resp.path("message").asText());
        }
        JsonNode contentNode = resp.path("output").path("choices").path(0).path("message").path("content");
        StringBuilder text = new StringBuilder();
        if (contentNode.isArray()) {
            for (JsonNode item : contentNode) {
                String processed = item.path("ocr_result").path("processed_text").asText("");
                String piece = StringUtils.hasText(processed) ? processed : item.path("text").asText("");
                if (StringUtils.hasText(piece)) {
                    if (text.length() > 0) {
                        text.append('\n');
                    }
                    text.append(piece);
                }
            }
        } else if (contentNode.isTextual()) {
            text.append(contentNode.asText());
        }
        if (text.length() == 0) {
            throw new IllegalStateException("DashScope OCR 未识别到任何文字");
        }
        return text.toString().trim();
    }

    private JsonNode post(String uri, Object body) {
        String apiKey = properties.getDashscope().getApiKey();
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("未配置 DashScope API Key（环境变量 AI_DASHSCOPE_API_KEY 或 DASHSCOPE_API_KEY）");
        }
        try {
            String json = restClient.post()
                    .uri(uri)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            return objectMapper.readTree(json == null || json.isBlank() ? "{}" : json);
        } catch (RestClientResponseException e) {
            throw new IllegalStateException("DashScope 接口调用失败(" + e.getStatusCode().value() + ")：" + truncate(e.getResponseBodyAsString()), e);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("DashScope 接口调用异常：" + e.getMessage(), e);
        }
    }

    private static String truncate(String text) {
        if (text == null) {
            return "";
        }
        return text.length() <= 300 ? text : text.substring(0, 300) + "...";
    }
}