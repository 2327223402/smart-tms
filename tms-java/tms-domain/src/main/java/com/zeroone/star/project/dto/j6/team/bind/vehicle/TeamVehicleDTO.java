package com.zeroone.star.project.dto.j6.team.bind.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * <p>
 * 描述：车队车辆关系操作传输数据
 * </p>
 * <p>
 * 添加和移除车队车辆时共用该对象。前端一次可以选择多辆车，
 * 后端根据请求接口区分新增关系或删除关系。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Schema(description = "车队车辆关系传输数据")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeamVehicleDTO {

    /**
     * 需要维护车辆关系的车队编号。
     * 后端会校验该车队是否存在，并以其所属企业作为车辆校验范围。
     */
    @Schema(description = "车队编号", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "车队编号不能为空")
    @Positive(message = "车队编号必须大于0")
    private Long teamId;

    /**
     * 需要添加或移除的车辆编号集合。
     * 不能为空，集合中的每个车辆编号都必须大于 0。
     */
    @Schema(description = "车辆编号集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请选择需要操作的车辆")
    private List<@NotNull(message = "车辆编号不能为空")
            @Positive(message = "车辆编号必须大于0") Long> vehicleIds;
}
