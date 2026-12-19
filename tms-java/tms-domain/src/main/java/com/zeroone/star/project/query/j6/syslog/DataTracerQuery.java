package com.zeroone.star.project.query.j6.syslog;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * <p>
 * 描述：单据操作记录查询数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "单据操作记录查询数据对象")
public class DataTracerQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据类型编码（数据字典 dataTracerBillType）
     */
    @Schema(description = "单据类型编码（1车辆 2挂车 3司机 4车队，取自数据字典 dataTracerBillType）", example = "2")
    private Integer businessType;

    /**
     * 单据ID
     */
    @Schema(description = "单据ID", example = "88250")
    private Long businessId;

    /**
     * 操作类型编码（数据字典 dataTracerOperateType）
     */
    @Schema(description = "操作类型编码（1新增 2修改 3删除 4审核 5分配负责人 6启用/停用 7绑定 8解绑，取自数据字典 dataTracerOperateType）",
            example = "2")
    private Integer operateType;

    /**
     * 操作人名称（模糊匹配）
     */
    @Schema(description = "操作人名称，支持模糊匹配", example = "王志强")
    private String operatorName;

    /**
     * 操作时间起
     */
    @Schema(description = "操作时间起，格式 yyyy-MM-dd", example = "2026-10-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
     * 操作时间止（按当天 23:59:59 处理）
     */
    @Schema(description = "操作时间止，格式 yyyy-MM-dd，查询时按当天 23:59:59 处理", example = "2026-10-31")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
     * 当前页码
     */
    @Schema(description = "当前页码，从 1 开始", example = "1")
    private Long pageIndex = 1L;

    /**
     * 每页显示最大数据条数
     */
    @Schema(description = "每页显示最大数据条数", example = "10")
    private Long pageSize = 10L;
}
