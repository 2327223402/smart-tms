package com.zeroone.star.ai.rag.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroone.star.ai.config.TmsAiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 描述：DashVector 客户端，通过 HTTP API 完成 Collection 重建、向量写入与相似度检索
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@Component
public class DashVectorClient {

    /**
     * 单次写入的最大文档条数
     */
    private static final int UPSERT_BATCH_SIZE = 20;

    /**
     * 创建 Collection 后的就绪等待次数与间隔
     */
    private static final int READY_RETRY_TIMES = 20;
    private static final long READY_RETRY_INTERVAL_MS = 500L;

    private final TmsAiProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public DashVectorClient(TmsAiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        String endpoint = properties.getDashvector().getEndpoint();
        String baseUrl = "";
        if (StringUtils.hasText(endpoint)) {
            baseUrl = endpoint.startsWith("http://") || endpoint.startsWith("https://") ? endpoint : "https://" + endpoint;
        }
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(15_000);
        factory.setReadTimeout(60_000);
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    /**
     * 重建知识库 Collection：先删除旧 Collection（不存在时忽略），再按约定维度与字段重新创建
     *
     * @return Collection 就绪耗时（毫秒）
     */
    public long recreateCollection() {
        String collection = collection();
        String endpoint = properties.getDashvector().getEndpoint();
        if (!StringUtils.hasText(endpoint) || !StringUtils.hasText(properties.getDashvector().getApiKey())) {
            throw new IllegalStateException("未配置 DashVector（环境变量 DASHVECTOR_ENDPOINT / DASHVECTOR_API_KEY）");
        }
        long start = System.currentTimeMillis();
        try {
            JsonNode resp = exchange(HttpMethod.DELETE, "/v1/collections/" + collection, null);
            log.info("删除旧 Collection {} 返回：code={}, message={}", collection, resp.path("code").asText(), resp.path("message").asText());
        } catch (Exception e) {
            // 首次建库或 Collection 不存在时删除会失败，属于正常情况
            log.info("跳过删除 Collection（可能不存在）：{}", e.getMessage());
        }
        // 删除可能是异步的，等待旧 Collection 从列表中消失后再创建同名 Collection
        for (int i = 0; i < READY_RETRY_TIMES; i++) {
            try {
                if (!listCollections().contains(collection)) {
                    break;
                }
            } catch (Exception ignored) {
                break;
            }
            sleep(READY_RETRY_INTERVAL_MS);
        }

        Map<String, String> fieldsSchema = new LinkedHashMap<>();
        fieldsSchema.put("content", "STRING");
        fieldsSchema.put("source", "STRING");
        fieldsSchema.put("title", "STRING");
        fieldsSchema.put("chunk_index", "INT");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", collection);
        body.put("dimension", properties.getDashscope().getEmbeddingDimension());
        body.put("metric", "cosine");
        body.put("fields_schema", fieldsSchema);

        JsonNode resp = exchange(HttpMethod.POST, "/v1/collections", body);
        checkCode(resp, "创建 Collection");
        log.info("已提交创建 Collection {}（维度 {}，Cosine）", collection, properties.getDashscope().getEmbeddingDimension());

        for (int i = 0; i < READY_RETRY_TIMES; i++) {
            try {
                if (listCollections().contains(collection)) {
                    return System.currentTimeMillis() - start;
                }
            } catch (Exception ignored) {
                // 继续等待
            }
            sleep(READY_RETRY_INTERVAL_MS);
        }
        throw new IllegalStateException("Collection 创建后未就绪：" + collection);
    }

    /**
     * 查询当前 Cluster 下的 Collection 列表
     */
    public List<String> listCollections() {
        JsonNode resp = exchange(HttpMethod.GET, "/v1/collections", null);
        checkCode(resp, "查询 Collection 列表");
        List<String> names = new ArrayList<>();
        resp.path("output").forEach(node -> names.add(node.asText()));
        return names;
    }

    /**
     * 批量写入或更新向量文档
     *
     * @param docs 文档列表，每项包含 id、vector、fields
     */
    public void upsert(List<Map<String, Object>> docs) {
        if (docs == null || docs.isEmpty()) {
            return;
        }
        String uri = "/v1/collections/" + collection() + "/docs/upsert";
        for (int i = 0; i < docs.size(); i += UPSERT_BATCH_SIZE) {
            List<Map<String, Object>> batch = docs.subList(i, Math.min(i + UPSERT_BATCH_SIZE, docs.size()));
            JsonNode resp = exchange(HttpMethod.POST, uri, Map.of("docs", batch));
            checkCode(resp, "写入向量文档");
            for (JsonNode item : resp.path("output")) {
                if (item.path("code").asInt(0) != 0) {
                    throw new IllegalStateException("写入向量文档失败（id=" + item.path("id").asText() + "）：" + item.path("message").asText());
                }
            }
        }
    }

    /**
     * 相似度检索：返回与查询向量最相近的 topK 个切片
     *
     * @param vector 查询向量
     * @param topK   召回数量
     * @return 命中切片列表
     */
    public List<VectorHit> query(float[] vector, int topK) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("vector", vector);
        body.put("topk", topK);
        body.put("include_fields", List.of("content", "source", "title", "chunk_index"));
        body.put("include_vector", false);

        JsonNode resp = exchange(HttpMethod.POST, "/v1/collections/" + collection() + "/query", body);
        checkCode(resp, "向量检索");
        List<VectorHit> hits = new ArrayList<>();
        for (JsonNode item : resp.path("output")) {
            JsonNode fields = item.path("fields");
            hits.add(new VectorHit(
                    item.path("id").asText(""),
                    fields.path("content").asText(""),
                    fields.path("source").asText(""),
                    fields.path("title").asText(""),
                    fields.path("chunk_index").asInt(0),
                    item.path("score").asDouble(0.0)
            ));
        }
        return hits;
    }

    private String collection() {
        return properties.getDashvector().getCollection();
    }

    private JsonNode exchange(HttpMethod method, String uri, Object body) {
        String apiKey = properties.getDashvector().getApiKey();
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("未配置 DashVector API Key（环境变量 DASHVECTOR_API_KEY）");
        }
        try {
            RestClient.RequestBodySpec spec = restClient.method(method)
                    .uri(uri)
                    .header("dashvector-auth-token", apiKey);
            RestClient.ResponseSpec responseSpec;
            if (body != null) {
                responseSpec = spec.contentType(MediaType.APPLICATION_JSON).body(body).retrieve();
            } else {
                responseSpec = spec.retrieve();
            }
            String json = responseSpec.body(String.class);
            return objectMapper.readTree(json == null || json.isBlank() ? "{}" : json);
        } catch (RestClientResponseException e) {
            String respBody = e.getResponseBodyAsString();
            if (respBody.length() > 300) {
                respBody = respBody.substring(0, 300) + "...";
            }
            throw new IllegalStateException("DashVector 接口调用失败(" + e.getStatusCode().value() + ")：" + respBody, e);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("DashVector 接口调用异常：" + e.getMessage(), e);
        }
    }

    private static void checkCode(JsonNode resp, String action) {
        int code = resp.path("code").asInt(-1);
        if (code != 0) {
            throw new IllegalStateException("DashVector " + action + "失败：" + resp.path("message").asText());
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}