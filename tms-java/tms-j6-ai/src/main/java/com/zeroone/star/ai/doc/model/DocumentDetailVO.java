package com.zeroone.star.ai.doc.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * <p>
 * 描述：单据识别记录详情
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
public class DocumentDetailVO {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "单据类型：WAYBILL / EXPENSE")
    private String docType;

    @Schema(description = "单据类型名称")
    private String docTypeName;

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "图片保存路径")
    private String filePath;

    @Schema(description = "状态：0 待复核，1 已确认，2 已驳回")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "是否需要人工复核")
    private Boolean needReview;

    @Schema(description = "整体置信度（已识别字段的最低置信度）")
    private Double confidence;

    @Schema(description = "模型识别的结构化字段（含值、置信度）")
    private Map<String, DocFieldResult> fields;

    @Schema(description = "复核确认后的最终字段（仅已确认记录有值）")
    private Map<String, String> finalData;

    @Schema(description = "OCR 原始文本")
    private String ocrText;

    @Schema(description = "复核人")
    private String reviewer;

    @Schema(description = "复核意见")
    private String reviewRemark;

    @Schema(description = "复核时间")
    private String reviewTime;

    @Schema(description = "创建时间")
    private String createTime;
}