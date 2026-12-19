package com.zeroone.star.project.dto.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 描述：移除车队司机数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 等待幸福
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
public class RemoveTeamDriverDTO {

    /**
     * 车队司机关联主键ID（必填）
     */
    @NotNull(message = "车队司机关联ID不能为空")
    @Schema(description = "车队司机关联主键ID（t_fleet_item.fleet_item_id，必填；须为司机类型 item_type=1）",
            example = "3001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long fleetItemId;
}
