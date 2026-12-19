package com.zeroone.star.ai.doc.controller;

import com.zeroone.star.ai.doc.model.DocReviewRequest;
import com.zeroone.star.ai.doc.model.DocumentDetailVO;
import com.zeroone.star.ai.doc.model.DocumentRecordsVO;
import com.zeroone.star.ai.doc.service.DocSchemaRegistry;
import com.zeroone.star.ai.doc.service.DocumentRecognitionService;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;

/**
 * <p>
 * 描述：单据智能识别与录入接口（上传识别 / 记录查询 / 人工复核入库）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/document")
@Tag(name = "AiDocument", description = "单据智能识别与录入")
public class DocumentController {

    private final DocumentRecognitionService recognitionService;
    private final DocSchemaRegistry schemaRegistry;

    public DocumentController(DocumentRecognitionService recognitionService,
                              DocSchemaRegistry schemaRegistry) {
        this.recognitionService = recognitionService;
        this.schemaRegistry = schemaRegistry;
    }

    @PostMapping(value = "/ocr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "单据识别并自动录入", description = "上传运单或报销单图片，经多模态 OCR 与结构化抽取后自动入库；低置信度或缺失必填字段时自动转人工复核")
    public JsonVO<DocumentDetailVO> ocr(
            @Parameter(description = "单据图片文件（png/jpg/jpeg/bmp/webp/gif/tif/tiff）") @RequestPart("file") MultipartFile file,
            @Parameter(description = "单据类型：WAYBILL 运单 / EXPENSE 报销单") @RequestParam("docType") String docType) {
        try {
            return JsonVO.success(recognitionService.recognize(file, docType));
        } catch (Exception e) {
            log.error("单据识别失败：{}", e.getMessage(), e);
            return JsonVO.fail(userMessage(e, "单据识别失败"));
        }
    }

    @GetMapping("/records")
    @Operation(summary = "分页查询识别记录", description = "支持按状态（0 待复核 / 1 已确认 / 2 已驳回）与单据类型筛选")
    public JsonVO<DocumentRecordsVO> records(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "状态：0 待复核，1 已确认，2 已驳回") @RequestParam(required = false) Integer status,
            @Parameter(description = "单据类型：WAYBILL / EXPENSE") @RequestParam(required = false) String docType) {
        try {
            return JsonVO.success(recognitionService.listRecords(pageNum, pageSize, status, docType));
        } catch (Exception e) {
            log.error("查询识别记录失败：{}", e.getMessage(), e);
            return JsonVO.fail(userMessage(e, "查询识别记录失败"));
        }
    }

    @GetMapping("/records/{id}")
    @Operation(summary = "查询识别记录详情", description = "返回结构化字段（含各字段置信度）、OCR 原文、复核结果等")
    public JsonVO<DocumentDetailVO> detail(@PathVariable Long id) {
        try {
            return JsonVO.success(recognitionService.detail(id));
        } catch (Exception e) {
            log.error("查询识别记录详情失败：{}", e.getMessage(), e);
            return JsonVO.fail(userMessage(e, "查询识别记录详情失败"));
        }
    }

    @PostMapping("/records/{id}/review")
    @Operation(summary = "人工复核单据", description = "复核通过时可用 fields 修正字段并写入最终数据；驳回时需填写复核意见")
    public JsonVO<DocumentDetailVO> review(@PathVariable Long id, @RequestBody DocReviewRequest request) {
        try {
            return JsonVO.success(recognitionService.review(id, request));
        } catch (Exception e) {
            log.error("单据复核失败：{}", e.getMessage(), e);
            return JsonVO.fail(userMessage(e, "单据复核失败"));
        }
    }

    @GetMapping("/schemas")
    @Operation(summary = "查询支持的单据类型与字段定义")
    public JsonVO<Collection<DocSchemaRegistry.DocSchema>> schemas() {
        return JsonVO.success(schemaRegistry.all());
    }

    private static String userMessage(Exception e, String fallback) {
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            return e.getMessage();
        }
        return fallback + "：" + e.getMessage();
    }
}