package com.zeroone.star.project.dto.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 描述：车辆批量审核数据对象
 * </p>
 * @author 灵檬
 * @version 1.0.0
 */
@Schema(description = "车辆批量审核数据对象")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleAuditDTO implements Serializable {
    /**
     * 车辆ID集合
     */
    @Schema(description = "车辆ID集合", example = "[1,2,3]", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "车辆ID集合不能为空")
    private List<Long> vehicleIdList;

    /**
     * 审核状态：2审核通过 3审核驳回
     */
    @Schema(description = "审核状态：2审核通过 3审核驳回", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;

    /**
     * 审核备注
     */
    @Schema(description = "审核备注", example = "信息无误")
    private String auditRemark;
}
