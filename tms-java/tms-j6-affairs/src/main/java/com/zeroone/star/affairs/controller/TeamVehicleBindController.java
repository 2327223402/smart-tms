package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.team.service.TeamDeleteService;
import com.zeroone.star.affairs.team.service.TeamVehicleBindService;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamDeleteDTO;
import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamVehicleDTO;
import com.zeroone.star.project.j6.team.bind.vehicle.TeamDeleteApis;
import com.zeroone.star.project.j6.team.bind.vehicle.TeamVehicleBindApis;
import com.zeroone.star.project.query.j6.team.bind.vehicle.TeamVehicleQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.team.bind.vehicle.TeamVehicleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 描述：车队与车辆绑定接口
 * </p>
 * <p>
 * 迁移说明：业务实现来自 team 服务的车队车辆绑定逻辑，接口路径保持
 * {@code /team/bind/vehicle/*} 与 {@code /team/modify/remove-teams} 不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 😳☁️ / 响宾
 * @version 1.0.0
 */
@Validated
@RestController
@RequestMapping("/team")
@Tag(name = "车队管理", description = "车队管理接口")
public class TeamVehicleBindController implements TeamVehicleBindApis, TeamDeleteApis {

    @Resource
    private TeamVehicleBindService teamVehicleBindService;

    @Resource
    private TeamDeleteService teamDeleteService;

    @Resource
    private OperateRecorder operateRecorder;

    @Override
    @Operation(summary = "获取车队车辆列表（条件+分页）", description = "按车队和车辆条件分页查询车队车辆")
    @GetMapping("/bind/vehicle/query-list")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "查询车队车辆列表成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"pageIndex\":1,\"pageSize\":10,\"total\":100,\"pages\":10,\"rows\":[{\"teamItemId\":1,\"teamId\":1,\"vehicleId\":1,\"vehicleNumber\":\"沪A12345\",\"vehiclePlateColorCode\":1,\"vehicleType\":\"H1\",\"owner\":\"上海某某物流有限公司\",\"model\":\"解放牌 CA4250\",\"auditStatus\":2,\"disabledFlag\":0,\"managerId\":1,\"bindTime\":\"2026-11-17 10:30:00\"}]}}"))),
            @ApiResponse(responseCode = "400", description = "车队编号为空或查询条件校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车队编号不能为空\",\"data\":null}")))
    })
    public JsonVO<PageDTO<TeamVehicleVO>> queryTeamVehicleList(
            @ParameterObject @Valid TeamVehicleQuery query) {
        return JsonVO.success(teamVehicleBindService.queryTeamVehicleList(query));
    }

    @Override
    @Operation(summary = "添加车队车辆", description = "批量添加车辆到指定车队，重复绑定会被忽略")
    @PostMapping("/bind/vehicle/add-vehicles")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "添加成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "添加车队车辆成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":2}"))),
            @ApiResponse(responseCode = "400", description = "车队编号或车辆编号集合为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"请选择需要操作的车辆\",\"data\":null}")))
    })
    public JsonVO<Integer> addTeamVehicles(@Valid @RequestBody TeamVehicleDTO dto) {
        JsonVO<Integer> result = JsonVO.success(teamVehicleBindService.addTeamVehicles(dto));
        // 实际新增数量大于 0 才留记录，重复绑定被全部忽略时不产生记录
        if (result.getData() != null && result.getData() > 0) {
            operateRecorder.record(BillType.TEAM, OperateType.BIND, dto.getTeamId(), "添加车队车辆");
        }
        return result;
    }

    @Override
    @Operation(summary = "移除车队车辆", description = "批量移除车队车辆关系，不删除车辆主数据")
    @PostMapping("/bind/vehicle/remove-vehicles")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "移除成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "移除车队车辆成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":2}"))),
            @ApiResponse(responseCode = "400", description = "车队编号或车辆编号集合为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"请选择需要操作的车辆\",\"data\":null}")))
    })
    public JsonVO<Integer> removeTeamVehicles(@Valid @RequestBody TeamVehicleDTO dto) {
        JsonVO<Integer> result = JsonVO.success(teamVehicleBindService.removeTeamVehicles(dto));
        // 实际移除数量大于 0 才留记录
        if (result.getData() != null && result.getData() > 0) {
            operateRecorder.record(BillType.TEAM, OperateType.UNBIND, dto.getTeamId(), "移除车队车辆");
        }
        return result;
    }

    @Override
    @Operation(summary = "删除车队（支持批量）", description = "独立删除车队并清理其车辆、司机关联关系")
    @PostMapping("/modify/remove-teams")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量删除车队成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":2}"))),
            @ApiResponse(responseCode = "400", description = "车队编号集合为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"请选择需要删除的车队\",\"data\":null}")))
    })
    public JsonVO<Integer> removeTeams(@Valid @RequestBody TeamDeleteDTO dto) {
        JsonVO<Integer> result = JsonVO.success(teamDeleteService.removeTeams(dto));
        // 批量删除时每个车队各留一条记录
        operateRecorder.recordBatch(BillType.TEAM, OperateType.DELETE, dto.getTeamIds(), "删除车队");
        return result;
    }
}
