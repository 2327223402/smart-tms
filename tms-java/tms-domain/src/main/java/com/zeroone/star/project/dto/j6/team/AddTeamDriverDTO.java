package com.zeroone.star.project.dto.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * <p>
 * 描述：添加车队司机数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 等待幸福
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
public class AddTeamDriverDTO {

    /**
     * 车队ID（必填）
     */
    @NotNull(message = "车队ID不能为空")
    @Schema(description = "车队ID（必填，车队须存在且未删除）", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long fleetId;

    /**
     * 司机ID列表（必填，司机须未删除且审核通过）
     */
    @NotEmpty(message = "司机ID列表不能为空")
    @Schema(description = "司机ID列表（必填，司机须未删除且审核通过 auditStatus=2；已关联司机会被自动过滤）",
            example = "[2001, 2002]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> driverIdList;
}
