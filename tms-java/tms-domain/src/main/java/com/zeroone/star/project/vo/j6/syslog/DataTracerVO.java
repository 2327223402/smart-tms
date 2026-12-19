package com.zeroone.star.project.vo.j6.syslog;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：单据操作记录列表显示数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "单据操作记录列表显示对象")
public class DataTracerVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 操作记录主键
     */
    @Schema(description = "操作记录主键", example = "209", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long dataTracerId;

    /**
     * 单据ID
     */
    @Schema(description = "单据ID", example = "88250", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long businessId;

    /**
     * 单据类型编码（数据字典 dataTracerBillType）
     */
    @Schema(description = "单据类型编码", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer businessType;

    /**
     * 单据类型名称（由数据字典翻译）
     */
    @Schema(description = "单据类型名称", example = "挂车", requiredMode = Schema.RequiredMode.REQUIRED)
    private String businessTypeDesc;

    /**
     * 操作类型编码（数据字典 dataTracerOperateType）
     */
    @Schema(description = "操作类型编码", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer operateType;

    /**
     * 操作类型名称（由数据字典翻译）
     */
    @Schema(description = "操作类型名称", example = "修改", requiredMode = Schema.RequiredMode.REQUIRED)
    private String operateTypeDesc;

    /**
     * 操作内容
     */
    @Schema(description = "操作内容", example = "修改挂车车牌号：豫C8888挂")
    private String operateContent;

    /**
     * 操作人ID
     */
    @Schema(description = "操作人ID", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long operatorId;

    /**
     * 操作人名称
     */
    @Schema(description = "操作人名称", example = "王志强", requiredMode = Schema.RequiredMode.REQUIRED)
    private String operatorName;

    /**
     * 操作人类型编码（数据字典 dataTracerOperatorType）
     */
    @Schema(description = "操作人类型编码", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer operatorType;

    /**
     * 操作人类型名称（由数据字典翻译）
     */
    @Schema(description = "操作人类型名称", example = "员工", requiredMode = Schema.RequiredMode.REQUIRED)
    private String operatorTypeDesc;

    /**
     * 操作IP
     */
    @Schema(description = "操作IP", example = "192.168.1.101")
    private String ip;

    /**
     * 操作时间
     */
    @Schema(description = "操作时间", example = "2026-10-14 10:23:41", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
