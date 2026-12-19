package com.zeroone.star.ai.doc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroone.star.ai.config.TmsAiProperties;
import com.zeroone.star.ai.doc.entity.AiDocumentDO;
import com.zeroone.star.ai.doc.mapper.AiDocumentMapper;
import com.zeroone.star.ai.doc.model.DocFieldResult;
import com.zeroone.star.ai.doc.model.DocReviewRequest;
import com.zeroone.star.ai.doc.model.DocumentDetailVO;
import com.zeroone.star.ai.doc.model.DocumentRecordsVO;
import com.zeroone.star.ai.rag.client.DashScopeClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <p>
 * 描述：单据智能识别与复核服务。
 * 流程：图片上传 → 多模态 OCR 提取文字 → 大模型结构化抽取（含字段置信度）→ 自动入库；
 * 置信度低于阈值或缺失必填字段时自动转人工复核，复核通过后写入最终字段。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@Service
public class DocumentRecognitionService {

    /** 状态：待复核 */
    public static final int STATUS_WAIT_REVIEW = 0;
    /** 状态：已确认（自动录入或人工复核通过） */
    public static final int STATUS_CONFIRMED = 1;
    /** 状态：已驳回 */
    public static final int STATUS_REJECTED = 2;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String OCR_PROMPT = "请识别图片中的所有文字，按原有阅读顺序逐行输出，尽量保留字段名与对应值（例如“运单号：YD20261219001”），不要添加任何解释或推测。";

    private static final String EXTRACT_SYSTEM_PROMPT = "你是一个严谨的单据信息抽取助手。你只输出符合要求的 JSON 对象，不输出任何解释文字，也不要使用 Markdown 代码块。";

    private static final Map<String, String> EXT_MIME = Map.of(
            "png", "image/png",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "bmp", "image/bmp",
            "webp", "image/webp",
            "gif", "image/gif",
            "tif", "image/tiff",
            "tiff", "image/tiff"
    );

    private final TmsAiProperties properties;
    private final DashScopeClient dashScopeClient;
    private final AiDocumentMapper documentMapper;
    private final DocSchemaRegistry schemaRegistry;
    private final ObjectMapper objectMapper;

    public DocumentRecognitionService(TmsAiProperties properties,
                                      DashScopeClient dashScopeClient,
                                      AiDocumentMapper documentMapper,
                                      DocSchemaRegistry schemaRegistry,
                                      ObjectMapper objectMapper) {
        this.properties = properties;
        this.dashScopeClient = dashScopeClient;
        this.documentMapper = documentMapper;
        this.schemaRegistry = schemaRegistry;
        this.objectMapper = objectMapper;
    }

    /**
     * 识别单据图片并自动入库
     *
     * @param file    上传的单据图片
     * @param docType 单据类型：WAYBILL 运单 / EXPENSE 报销单
     * @return 识别记录详情
     */
    public DocumentDetailVO recognize(MultipartFile file, String docType) {
        DocSchemaRegistry.DocSchema schema = schemaRegistry.get(docType);
        if (schema == null) {
            throw new IllegalArgumentException("不支持的单据类型：" + docType + "，可选值：WAYBILL、EXPENSE");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        String originalName = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "unknown";
        String ext = extension(originalName);
        String mimeType = EXT_MIME.get(ext);
        if (mimeType == null) {
            throw new IllegalArgumentException("仅支持上传图片格式的单据（png/jpg/jpeg/bmp/webp/gif/tif/tiff）");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException("读取上传文件失败", e);
        }

        // 1. 保存单据图片到本地上传目录
        Path uploadDir = Paths.get(properties.getDoc().getUploadDir()).toAbsolutePath().normalize();
        Path savedPath;
        try {
            Files.createDirectories(uploadDir);
            savedPath = uploadDir.resolve(UUID.randomUUID().toString().replace("-", "") + "." + ext);
            Files.write(savedPath, bytes);
        } catch (IOException e) {
            throw new IllegalStateException("保存单据图片失败：" + e.getMessage(), e);
        }

        // 2. 多模态模型 OCR：图片 → 文字
        String ocrText = dashScopeClient.ocr(bytes, mimeType, OCR_PROMPT);

        // 3. 大模型结构化抽取：文字 → 字段 + 置信度
        Map<String, DocFieldResult> fields = extractFields(schema, ocrText);

        // 4. 计算整体置信度并判定是否需要人工复核
        List<String> missingRequired = new ArrayList<>();
        boolean hasValue = false;
        double minConfidence = 1.0;
        for (DocSchemaRegistry.FieldDef def : schema.fields()) {
            DocFieldResult r = fields.get(def.key());
            boolean hasText = r != null && StringUtils.hasText(r.getValue());
            if (hasText) {
                hasValue = true;
                double conf = r.getConfidence() == null ? 0.0 : r.getConfidence();
                minConfidence = Math.min(minConfidence, conf);
            }
            if (schema.requiredKeys().contains(def.key()) && !hasText) {
                missingRequired.add(def.label());
            }
        }
        double overall = hasValue ? round4(minConfidence) : 0.0;
        double threshold = properties.getDoc().getConfidenceThreshold();
        boolean needReview = !missingRequired.isEmpty() || overall < threshold;

        // 5. 落库
        AiDocumentDO record = new AiDocumentDO();
        record.setDocType(schema.code());
        record.setFileName(originalName);
        record.setFilePath(savedPath.toString());
        record.setStatus(needReview ? STATUS_WAIT_REVIEW : STATUS_CONFIRMED);
        record.setNeedReview(needReview ? 1 : 0);
        record.setConfidence(BigDecimal.valueOf(overall));
        record.setStructuredData(writeJson(fields));
        record.setOcrText(ocrText);
        record.setDeleted(0);
        documentMapper.insert(record);

        log.info("单据识别完成：id={}，类型={}，整体置信度={}，缺失必填字段={}，需人工复核={}",
                record.getId(), schema.code(), overall, missingRequired, needReview);
        return toDetail(documentMapper.selectById(record.getId()));
    }

    /**
     * 分页查询识别记录
     */
    public DocumentRecordsVO listRecords(int pageNum, int pageSize, Integer status, String docType) {
        int page = Math.max(pageNum, 1);
        int size = Math.min(Math.max(pageSize, 1), 100);
        LambdaQueryWrapper<AiDocumentDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiDocumentDO::getDeleted, 0);
        if (status != null) {
            wrapper.eq(AiDocumentDO::getStatus, status);
        }
        if (StringUtils.hasText(docType)) {
            wrapper.eq(AiDocumentDO::getDocType, docType.trim().toUpperCase());
        }
        Long totalCount = documentMapper.selectCount(wrapper);
        long total = totalCount == null ? 0L : totalCount;

        wrapper.orderByDesc(AiDocumentDO::getId);
        wrapper.last("LIMIT " + (long) (page - 1) * size + ", " + size);
        List<AiDocumentDO> records = documentMapper.selectList(wrapper);

        List<DocumentRecordsVO.Item> rows = new ArrayList<>(records.size());
        for (AiDocumentDO item : records) {
            DocSchemaRegistry.DocSchema schema = schemaRegistry.get(item.getDocType());
            rows.add(DocumentRecordsVO.Item.builder()
                    .id(item.getId())
                    .docType(item.getDocType())
                    .docTypeName(schema == null ? item.getDocType() : schema.name())
                    .fileName(item.getFileName())
                    .status(item.getStatus())
                    .statusName(statusName(item.getStatus()))
                    .needReview(Integer.valueOf(1).equals(item.getNeedReview()))
                    .confidence(toDouble(item.getConfidence()))
                    .createTime(formatTime(item.getCreateTime()))
                    .reviewTime(formatTime(item.getReviewTime()))
                    .build());
        }
        return DocumentRecordsVO.builder()
                .total(total)
                .pageNum(page)
                .pageSize(size)
                .rows(rows)
                .build();
    }

    /**
     * 查询单条识别记录详情
     */
    public DocumentDetailVO detail(Long id) {
        AiDocumentDO record = documentMapper.selectById(id);
        if (record == null || Integer.valueOf(1).equals(record.getDeleted())) {
            throw new IllegalArgumentException("单据记录不存在：" + id);
        }
        return toDetail(record);
    }

    /**
     * 人工复核：通过则把最终字段写入 final_data 并置为已确认；驳回则置为已驳回
     */
    public DocumentDetailVO review(Long id, DocReviewRequest request) {
        if (request == null || request.getApproved() == null) {
            throw new IllegalArgumentException("approved 不能为空");
        }
        AiDocumentDO record = documentMapper.selectById(id);
        if (record == null || Integer.valueOf(1).equals(record.getDeleted())) {
            throw new IllegalArgumentException("单据记录不存在：" + id);
        }
        DocSchemaRegistry.DocSchema schema = schemaRegistry.get(record.getDocType());
        if (schema == null) {
            throw new IllegalStateException("未知单据类型：" + record.getDocType());
        }

        if (Boolean.TRUE.equals(request.getApproved())) {
            // 以模型识别结果打底，再用人工修正的字段覆盖
            Map<String, String> finalData = new LinkedHashMap<>();
            Map<String, DocFieldResult> structured = readFields(record.getStructuredData());
            for (DocSchemaRegistry.FieldDef def : schema.fields()) {
                DocFieldResult r = structured.get(def.key());
                finalData.put(def.key(), r == null || r.getValue() == null ? "" : r.getValue());
            }
            if (request.getFields() != null) {
                request.getFields().forEach((key, value) -> {
                    if (schema.fieldLabel(key) != null) {
                        finalData.put(key, value == null ? "" : value.trim());
                    }
                });
            }
            List<String> missing = new ArrayList<>();
            for (String key : schema.requiredKeys()) {
                if (!StringUtils.hasText(finalData.get(key))) {
                    missing.add(schema.fieldLabel(key));
                }
            }
            if (!missing.isEmpty()) {
                throw new IllegalArgumentException("复核确认失败，必填字段不能为空：" + String.join("、", missing));
            }
            record.setFinalData(writeJson(finalData));
            record.setStatus(STATUS_CONFIRMED);
        } else {
            if (!StringUtils.hasText(request.getRemark())) {
                throw new IllegalArgumentException("驳回时必须填写复核意见");
            }
            record.setStatus(STATUS_REJECTED);
        }

        record.setNeedReview(0);
        record.setReviewer(StringUtils.hasText(request.getReviewer()) ? request.getReviewer().trim() : "人工复核");
        record.setReviewRemark(request.getRemark() == null ? "" : request.getRemark().trim());
        record.setReviewTime(LocalDateTime.now());
        documentMapper.updateById(record);

        log.info("单据复核完成：id={}，结果={}，复核人={}", id, Boolean.TRUE.equals(request.getApproved()) ? "通过" : "驳回", record.getReviewer());
        return toDetail(documentMapper.selectById(id));
    }

    /**
     * 调用大模型从 OCR 文本中抽取结构化字段与置信度
     */
    private Map<String, DocFieldResult> extractFields(DocSchemaRegistry.DocSchema schema, String ocrText) {
        String raw = dashScopeClient.chat(EXTRACT_SYSTEM_PROMPT, buildExtractPrompt(schema, ocrText));
        JsonNode root = parseJsonObject(raw);
        JsonNode fieldsNode = root.path("fields");

        Map<String, DocFieldResult> result = new LinkedHashMap<>();
        for (DocSchemaRegistry.FieldDef def : schema.fields()) {
            JsonNode node = fieldsNode.path(def.key());
            String value = "";
            double confidence = 0.0;
            if (node.isObject()) {
                JsonNode valueNode = node.path("value");
                if (!valueNode.isMissingNode() && !valueNode.isNull()) {
                    value = valueNode.asText("").trim();
                }
                confidence = node.path("confidence").asDouble(0.0);
            } else if (node.isTextual() || node.isNumber()) {
                value = node.asText("").trim();
                confidence = 0.9;
            }
            if ("null".equalsIgnoreCase(value)) {
                value = "";
            }
            confidence = Math.max(0.0, Math.min(1.0, confidence));
            if (!StringUtils.hasText(value)) {
                confidence = 0.0;
            }
            result.put(def.key(), DocFieldResult.of(value, round4(confidence)));
        }
        return result;
    }

    private String buildExtractPrompt(DocSchemaRegistry.DocSchema schema, String ocrText) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请从下面的单据 OCR 文本中提取结构化字段信息。\n");
        prompt.append("单据类型：").append(schema.name()).append("\n");
        prompt.append("OCR 文本：\n\"\"\"\n").append(ocrText).append("\n\"\"\"\n\n");
        prompt.append("请严格只输出一个 JSON 对象，格式如下（不要输出 Markdown 代码块，不要输出任何其他文字）：\n");
        prompt.append("{\"fields\": {\"字段key\": {\"value\": \"字段值\", \"confidence\": 0.98}}}\n");
        prompt.append("需要提取的字段（字段key（中文名）：说明）：\n");
        for (DocSchemaRegistry.FieldDef def : schema.fields()) {
            prompt.append("- ").append(def.key()).append("（").append(def.label()).append("）\n");
        }
        prompt.append("\n要求：\n");
        prompt.append("1. 只使用 OCR 文本中出现的信息，严禁编造；找不到的字段 value 填空字符串 \"\"，confidence 填 0。\n");
        prompt.append("2. confidence 为 0~1 之间的小数，表示该字段提取结果的置信程度；文字清晰、字段明确时给 0.95 以上，存在模糊、歧义或需要推测时给较低分。\n");
        prompt.append("3. 所有 value 一律使用字符串，保留 OCR 原文中的写法，可去掉单位与多余空格。\n");
        return prompt.toString();
    }

    private JsonNode parseJsonObject(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.startsWith("```")) {
            int firstLineEnd = text.indexOf('\n');
            if (firstLineEnd > 0) {
                text = text.substring(firstLineEnd + 1);
            }
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3);
            }
            text = text.trim();
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            String preview = raw == null ? "" : raw.substring(0, Math.min(120, raw.length()));
            throw new IllegalStateException("模型未返回合法的结构化 JSON：" + preview);
        }
        try {
            return objectMapper.readTree(text.substring(start, end + 1));
        } catch (Exception e) {
            throw new IllegalStateException("解析模型返回的 JSON 失败：" + e.getMessage(), e);
        }
    }

    private DocumentDetailVO toDetail(AiDocumentDO record) {
        DocSchemaRegistry.DocSchema schema = schemaRegistry.get(record.getDocType());
        return DocumentDetailVO.builder()
                .id(record.getId())
                .docType(record.getDocType())
                .docTypeName(schema == null ? record.getDocType() : schema.name())
                .fileName(record.getFileName())
                .filePath(record.getFilePath())
                .status(record.getStatus())
                .statusName(statusName(record.getStatus()))
                .needReview(Integer.valueOf(1).equals(record.getNeedReview()))
                .confidence(toDouble(record.getConfidence()))
                .fields(readFields(record.getStructuredData()))
                .finalData(readStringMap(record.getFinalData()))
                .ocrText(record.getOcrText())
                .reviewer(record.getReviewer())
                .reviewRemark(record.getReviewRemark())
                .reviewTime(formatTime(record.getReviewTime()))
                .createTime(formatTime(record.getCreateTime()))
                .build();
    }

    private Map<String, DocFieldResult> readFields(String json) {
        if (!StringUtils.hasText(json)) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, DocFieldResult>>() {
            });
        } catch (Exception e) {
            log.warn("解析结构化字段 JSON 失败：{}", e.getMessage());
            return new LinkedHashMap<>();
        }
    }

    private Map<String, String> readStringMap(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, String>>() {
            });
        } catch (Exception e) {
            log.warn("解析最终字段 JSON 失败：{}", e.getMessage());
            return null;
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("序列化字段 JSON 失败：" + e.getMessage(), e);
        }
    }

    private static String statusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case STATUS_WAIT_REVIEW -> "待复核";
            case STATUS_CONFIRMED -> "已确认";
            case STATUS_REJECTED -> "已驳回";
            default -> "未知";
        };
    }

    private static String formatTime(LocalDateTime time) {
        return time == null ? null : time.format(TIME_FORMATTER);
    }

    private static Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    private static double round4(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }

    private static String extension(String filename) {
        int idx = filename.lastIndexOf('.');
        return idx >= 0 ? filename.substring(idx + 1).toLowerCase() : "";
    }
}