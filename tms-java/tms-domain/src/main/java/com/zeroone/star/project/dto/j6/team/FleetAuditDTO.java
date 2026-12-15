package com.zeroone.star.project.dto.j6.team;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 描述：车队批量审核数据对象
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@Data
@Schema(description = "车队批量审核数据对象")
public class FleetAuditDTO implements Serializable {

    /**
     * 车队ID集合（必填，至少一个，对应 t_fleet.fleet_id）
     */
    @ArraySchema(
            arraySchema = @Schema(description = "车队ID集合"),
            schema = @Schema(implementation = Long.class, example = "1"),
            minItems = 1
    )
    @NotEmpty(message = "车队ID集合不能为空")
    private List<
            @NotNull(message = "车队ID不能为空")
            @Positive(message = "车队ID必须为正数")
                    Long> fleetIdList;

    /**
     * 审核状态（必填，只能为2审核通过或3审核驳回）
     */
    @Schema(description = "审核状态: 2审核通过 3审核驳回", example = "2")
    @NotNull(message = "审核状态不能为空")
    @Min(value = 2, message = "审核状态只能为2(通过)或3(驳回)")
    @Max(value = 3, message = "审核状态只能为2(通过)或3(驳回)")
    private Integer auditStatus;

    /**
     * 审核备注
     */
    @Schema(description = "审核备注", example = "信息无误")
    @Size(max = 200, message = "审核备注不能超过200个字符")
    private String auditRemark;
}
