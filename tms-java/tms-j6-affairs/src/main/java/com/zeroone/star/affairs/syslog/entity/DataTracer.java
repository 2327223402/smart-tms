package com.zeroone.star.affairs.syslog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：单据操作记录实体（对应表 t_data_tracer）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@TableName("t_data_tracer")
public class DataTracer implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 操作记录主键
     */
    @TableId(value = "data_tracer_id", type = IdType.ASSIGN_ID)
    private Long dataTracerId;

    /**
     * 各种单据的id
     */
    private Long businessId;

    /**
     * 单据类型编码（数据字典 dataTracerBillType）
     */
    private Integer businessType;

    /**
     * 单据类型名称
     */
    private String businessTypeDesc;

    /**
     * 操作类型编码（数据字典 dataTracerOperateType）
     */
    private Integer operateType;

    /**
     * 操作类型名称
     */
    private String operateTypeDesc;

    /**
     * 操作内容
     */
    private String operateContent;

    /**
     * 不同点
     */
    private String diff;

    /**
     * 操作人id
     */
    private Long operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 操作人类型编码（数据字典 dataTracerOperatorType）
     */
    private Integer operatorType;

    /**
     * 操作人类型描述
     */
    private String operatorTypeDesc;

    /**
     * 额外信息
     */
    private String extraData;

    /**
     * 操作IP
     */
    private String ip;

    /**
     * 浏览器标识
     */
    private String userAgent;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
