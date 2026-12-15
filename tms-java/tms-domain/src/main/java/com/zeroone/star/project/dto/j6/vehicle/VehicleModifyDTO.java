package com.zeroone.star.project.dto.j6.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 车辆修改DTO，字段与新增一致，额外携带车辆ID
 * </p>
 *
 * @author 会走位的土豆雷
 * @since 2026-11-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "车辆修改对象")
public class VehicleModifyDTO extends VehicleAddDTO {

    @Schema(description = "车辆ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;
}