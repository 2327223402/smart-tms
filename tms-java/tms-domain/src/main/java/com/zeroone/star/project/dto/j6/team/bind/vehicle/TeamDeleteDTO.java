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
 * 描述：车队批量删除传输数据
 * </p>
 * <p>
 * 独立删除接口使用该对象提交一个或多个车队编号。
 * 后端在同一事务中删除车队关联关系和车队主数据。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Schema(description = "车队批量删除传输数据")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeamDeleteDTO {

    /**
     * 待删除的车队编号集合。
     * 不允许为空，且每个车队编号都必须大于 0。
     */
    @Schema(description = "车队编号集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请选择需要删除的车队")
    private List<@NotNull(message = "车队编号不能为空")
            @Positive(message = "车队编号必须大于0") Long> teamIds;
}
