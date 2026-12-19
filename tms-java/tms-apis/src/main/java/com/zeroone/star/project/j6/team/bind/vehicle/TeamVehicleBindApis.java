package com.zeroone.star.project.j6.team.bind.vehicle;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamVehicleDTO;
import com.zeroone.star.project.query.j6.team.bind.vehicle.TeamVehicleQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.team.bind.vehicle.TeamVehicleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * <p>
 * 描述：车队车辆关系维护 API
 * </p>
 * <p>
 * 负责 PC 管理端车队车辆关系业务，包括分页查询车队车辆、
 * 批量添加车队车辆和批量移除车队车辆。
 * </p>
 * <p>
 * 业务边界：
 * <ul>
 * <li>所有车辆操作必须限定在指定车队内。</li>
 * <li>车辆必须存在、未删除，并且与车队属于同一企业。</li>
 * <li>添加时重复绑定会被忽略，不产生重复关系。</li>
 * <li>移除只删除 {@code item_type = 2} 的车辆关系。</li>
 * </ul>
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Validated
@Tag(name = "车队管理", description = "车队管理接口")
public interface TeamVehicleBindApis {

    /**
     * 根据条件分页查询指定车队下的车辆。
     * <p>
     * 请求路径：{@code GET /team/bind/vehicle/query-list}
     * </p>
     * <p>
     * 查询结果只包含未逻辑删除的车辆，并通过关系表过滤
     * {@code item_type = 2}，不会返回车队关联的司机。
     * </p>
     *
     * @param query 车队编号、车牌号、车辆类型、审核状态、禁用状态和分页参数
     * @return 车队车辆分页数据，每行包含车辆信息和绑定时间
     * @throws IllegalArgumentException 车队不存在或查询条件不合法时抛出
     */
    @Operation(summary = "获取车队车辆列表", description = "按车队和车辆条件分页查询车队车辆")
    @GetMapping("/bind/vehicle/query-list")
    JsonVO<PageDTO<TeamVehicleVO>> queryTeamVehicleList(
            @ParameterObject @Valid TeamVehicleQuery query);

    /**
     * 将一个或多个车辆添加到指定车队。
     * <p>
     * 请求路径：{@code POST /team/bind/vehicle/add-vehicles}
     * </p>
     * <p>
     * 后端会去重车辆编号、校验车辆所属企业，并忽略已经绑定的车辆。
     * </p>
     *
     * @param dto 车队编号和待绑定车辆编号集合
     * @return 实际新增的车队车辆关系数量
     * @throws IllegalArgumentException 车辆不存在、车辆已删除或车辆与车队企业不一致时抛出
     * @throws IllegalStateException 当前请求无法获取登录用户时抛出
     */
    @Operation(summary = "添加车队车辆", description = "批量添加车辆到指定车队，重复绑定会被忽略")
    @PostMapping("/bind/vehicle/add-vehicles")
    JsonVO<Integer> addTeamVehicles(@Valid @RequestBody TeamVehicleDTO dto);

    /**
     * 从指定车队中移除一个或多个车辆。
     * <p>
     * 请求路径：{@code POST /team/bind/vehicle/remove-vehicles}
     * </p>
     * <p>
     * 只删除当前车队和指定车辆之间的车辆关系，
     * 不删除车辆主数据，也不影响司机关联关系。
     * </p>
     *
     * @param dto 车队编号和待移除车辆编号集合
     * @return 实际移除的车队车辆关系数量
     * @throws IllegalArgumentException 车队不存在时抛出
     */
    @Operation(summary = "移除车队车辆", description = "批量移除车队车辆关系，不删除车辆主数据")
    @PostMapping("/bind/vehicle/remove-vehicles")
    JsonVO<Integer> removeTeamVehicles(@Valid @RequestBody TeamVehicleDTO dto);
}
