package com.zeroone.star.project.vo.j6.trailer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：挂车视图对象
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Schema(description = "挂车视图对象")
@Data
public class TrailerVO {

    @Schema(description = "挂车ID")
    private Long trailerId;

    @Schema(description = "审核状态 1待审核 2审核通过 3审核驳回")
    private Integer auditStatus;

    @Schema(description = "挂车车牌号")
    private String trailerPlateNumber;

    @Schema(description = "业务模式")
    private Integer businessMode;

    @Schema(description = "负责人ID")
    private Long managerId;

    @Schema(description = "车辆识别码")
    private String vin;

    @Schema(description = "车辆类型")
    private String vehicleType;

    @Schema(description = "车牌颜色")
    private Integer plateColor;

    @Schema(description = "载重能力（千克）")
    private BigDecimal loadCapacity;

    @Schema(description = "重量（千克）")
    private BigDecimal weight;

    @Schema(description = "实际所有者")
    private String actualOwner;

    @Schema(description = "车辆行驶证原件")
    private String vehicleLicenseOriginal;

    @Schema(description = "车辆行驶证副本")
    private String vehicleLicenseCopy;

    @Schema(description = "注册日期")
    private LocalDateTime registrationDate;

    @Schema(description = "发行日期")
    private LocalDateTime issueDate;
}