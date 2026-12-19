package com.zeroone.star.ai.doc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：AI 单据识别记录实体，对应表 t_ai_document
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Data
@TableName("t_ai_document")
public class AiDocumentDO {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 单据类型：WAYBILL 运单 / EXPENSE 报销单 */
    private String docType;

    /** 原始文件名 */
    private String fileName;

    /** 图片保存路径 */
    private String filePath;

    /** 状态：0 待复核，1 已确认，2 已驳回 */
    private Integer status;

    /** 是否需要人工复核：1 是，0 否 */
    private Integer needReview;

    /** 整体置信度（取已识别字段的最低置信度） */
    private BigDecimal confidence;

    /** 结构化字段 JSON（含 value 与 confidence） */
    private String structuredData;

    /** 复核确认后的最终字段 JSON */
    private String finalData;

    /** OCR 原始文本 */
    private String ocrText;

    /** 复核人 */
    private String reviewer;

    /** 复核意见 */
    private String reviewRemark;

    /** 复核时间 */
    private LocalDateTime reviewTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删除，1 已删除 */
    private Integer deleted;
}