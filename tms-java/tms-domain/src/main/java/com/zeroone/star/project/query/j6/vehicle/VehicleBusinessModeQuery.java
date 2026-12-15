package com.zeroone.star.project.query.j6.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * <p>
 * 车辆经营方式修改参数
 * </p>
 *
 * @author 会走位的土豆雷
 * @since 2026-11-21
 */
@Data
@Schema(description = "车辆经营方式修改对象")
public class VehicleBusinessModeQuery {

    @Schema(description = "车辆ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;

    @Schema(description = "经营方式：1内管 2挂靠", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "经营方式不能为空")
    private Integer businessMode;
}