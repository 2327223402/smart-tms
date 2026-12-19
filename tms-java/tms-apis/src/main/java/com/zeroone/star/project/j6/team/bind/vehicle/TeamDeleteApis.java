package com.zeroone.star.project.j6.team.bind.vehicle;

import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamDeleteDTO;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * <p>
 * 描述：车队独立删除 API
 * </p>
 * <p>
 * 该接口独立于车队新增、修改和审核接口，专门负责批量删除车队。
 * 删除操作会同时清理车队的车辆和司机关联关系。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Validated
@Tag(name = "车队管理", description = "车队管理接口")
public interface TeamDeleteApis {

    /**
     * 批量删除指定车队及其关联关系。
     * <p>
     * 请求路径：{@code POST /team/modify/remove-teams}
     * </p>
     * <p>
     * 后端先校验所有车队是否都存在，然后在同一个事务中删除
     * {@code t_fleet_item} 关联关系和 {@code t_fleet} 车队主数据。
     * </p>
     *
     * @param dto 待删除车队编号集合
     * @return 实际删除的车队数量
     * @throws IllegalArgumentException 存在不存在的车队编号时抛出
     * @throws IllegalStateException 当前请求无法获取登录用户时抛出
     */
    @Operation(summary = "批量删除车队", description = "独立删除车队并清理其车辆、司机关联关系")
    @PostMapping("/modify/remove-teams")
    JsonVO<Integer> removeTeams(@Valid @RequestBody TeamDeleteDTO dto);
}
