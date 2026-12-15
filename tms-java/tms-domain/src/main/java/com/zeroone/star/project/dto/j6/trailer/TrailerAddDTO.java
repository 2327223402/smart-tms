package com.zeroone.star.project.dto.j6.trailer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：挂车新增数据传输对象
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Schema(description = "挂车新增数据传输对象")
@Data
public class TrailerAddDTO {

    @Schema(description = "挂车车牌号", requiredMode = Schema.RequiredMode.REQUIRED, example = "挂E12345")
    @NotBlank(message = "挂车车牌号不能为空")
    private String trailerPlateNumber;

    @Schema(description = "业务模式", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "业务模式不能为空")
    private Integer businessMode;

    @Schema(description = "负责人ID", example = "1")
    private Long managerId;

    @Schema(description = "车辆识别码", example = "LV1234567890")
    private String vin;

    @Schema(description = "车辆类型", example = "重型半挂牵引车")
    private String vehicleType;

    @Schema(description = "车牌颜色", example = "1")
    private Integer plateColor;

    @Schema(description = "载重能力（千克）", example = "30000.00")
    private BigDecimal loadCapacity;

    @Schema(description = "重量（千克）", example = "8000.00")
    private BigDecimal weight;

    @Schema(description = "实际所有者", example = "张三")
    private String actualOwner;

    @Schema(description = "车辆行驶证原件", example = "url")
    private String vehicleLicenseOriginal;

    @Schema(description = "车辆行驶证副本", example = "url")
    private String vehicleLicenseCopy;

    @Schema(description = "注册日期")
    private LocalDateTime registrationDate;

    @Schema(description = "发行日期")
    private LocalDateTime issueDate;
}