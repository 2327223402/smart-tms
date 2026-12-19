package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.vehicle.service.IVehicleManageService;
import com.zeroone.star.affairs.vehicle.service.IVehicleService;
import com.zeroone.star.project.dto.vehicle.VehicleAuditDTO;
import com.zeroone.star.project.dto.vehicle.VehicleBatchDTO;
import com.zeroone.star.project.dto.vehicle.VehicleManagerUpdateDTO;
import com.zeroone.star.project.query.j6.vehicle.VehicleBusinessModeQuery;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * <p>
 * 描述：车辆审核、启停、负责人与经营方式维护接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 灵檬
 * @version 1.0.0
 */
@RestController
@RequestMapping("/vehicle")
@Validated
@Tag(name = "车辆管理", description = "车辆管理接口")
public class VehicleActionController {

    @Resource
    private IVehicleService vehicleService;

    @Resource
    private IVehicleManageService vehicleManageService;

    @Resource
    private OperateRecorder operateRecorder;

    @Operation(summary = "审核车辆（支持批量）", description = "对多个车辆批量审核，审核状态 2 为通过、3 为驳回")
    @PostMapping("batch/audit")
    @Parameter(name = "vehicleIds", description = "车辆ID列表，逗号分隔", required = true, example = "1,2,3")
    @Parameter(name = "auditStatus", description = "审核状态：2审核通过 3审核驳回", required = true, example = "2")
    @Parameter(name = "auditRemark", description = "审核备注", example = "信息无误")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "批量审核成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量审核车辆成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车辆ID列表或审核状态为空、审核状态不合法",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车辆ID列表不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> batchAudit(@RequestParam String vehicleIds,
                                   @RequestParam Integer auditStatus,
                                   @RequestParam(required = false) String auditRemark) {
        VehicleAuditDTO dto = new VehicleAuditDTO();
        dto.setVehicleIdList(parseIds(vehicleIds));
        dto.setAuditStatus(auditStatus);
        dto.setAuditRemark(auditRemark);
        if (!vehicleService.batchAudit(dto)) {
            return JsonVO.fail("批量审核失败");
        }
        // 审核结果：2 审核通过，3 审核驳回
        String auditResult = Integer.valueOf(2).equals(auditStatus) ? "审核通过" : "审核驳回";
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.AUDIT, dto.getVehicleIdList(),
                "批量审核车辆：" + auditResult);
        return JsonVO.success(null);
    }

    @Operation(summary = "启/禁用车辆（支持批量）", description = "修改车辆的启用状态，0 启用、1 禁用")
    @PutMapping("status")
    @Parameter(name = "vehicleId", description = "车辆ID", required = true, example = "1")
    @Parameter(name = "disabledFlag", description = "禁用状态：0启用 1禁用", required = true, example = "1")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "操作成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "启停车辆成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车辆ID或禁用状态为空、车辆不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "操作失败",
                                    value = "{\"code\":9999,\"message\":\"车辆不存在\",\"data\":null}")))
    })
    public JsonVO<Void> changeStatus(@RequestParam Long vehicleId, @RequestParam Integer disabledFlag) {
        VehicleBatchDTO dto = new VehicleBatchDTO();
        dto.setVehicleIdList(List.of(vehicleId));
        // 1 禁用，0 启用
        boolean disabled = Integer.valueOf(1).equals(disabledFlag);
        boolean ok = disabled
                ? vehicleService.batchDisabled(dto)
                : vehicleService.batchEnabled(dto);
        if (!ok) {
            return JsonVO.fail("修改车辆状态失败");
        }
        operateRecorder.record(BillType.VEHICLE, OperateType.ENABLE, vehicleId,
                disabled ? "停用车辆" : "启用车辆");
        return JsonVO.success(null);
    }

    /**
     * 与 {@link VehicleModifyController} 的 /vehicle/modify-business-mode 为同一 service 方法的
     * 重复入口（来源模块 VehicleManageApis 只保留后者），接口保持可用但不在文档中重复展示。
     */
    @Hidden
    @Operation(summary = "修改经营方式", description = "单独修改车辆的经营方式（内管/挂靠等），不影响其他档案信息")
    @PutMapping("business-mode")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改经营方式成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车辆ID或经营方式为空、车辆不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车辆ID不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> modifyBusinessMode(@RequestBody @Validated VehicleBusinessModeQuery query) {
        vehicleManageService.modifyBusinessMode(query);
        operateRecorder.record(BillType.VEHICLE, OperateType.UPDATE, query.getVehicleId(), "修改经营方式");
        return JsonVO.success(null);
    }

    @Operation(summary = "分配负责人（支持批量）", description = "为多个车辆批量设置负责人")
    @PostMapping("batch/assign")
    @Parameter(name = "vehicleIds", description = "车辆ID列表，逗号分隔", required = true, example = "1,2,3")
    @Parameter(name = "managerId", description = "负责人ID", required = true, example = "1")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "批量分配成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量分配负责人成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车辆ID列表或负责人ID为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车辆ID列表不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> batchAssign(@RequestParam List<Long> vehicleIds,
                                    @RequestParam Long managerId) {
        VehicleManagerUpdateDTO dto = new VehicleManagerUpdateDTO();
        dto.setVehicleIdList(vehicleIds);
        dto.setManagerId(managerId);
        if (!vehicleService.updateManager(dto)) {
            return JsonVO.fail("批量设置负责人失败");
        }
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.ASSIGN, vehicleIds, "批量分配负责人");
        return JsonVO.success(null);
    }

    @Operation(summary = "删除车辆（支持批量）", description = "按车辆ID列表批量逻辑删除车辆")
    @PostMapping("batch/delete")
    @Parameter(name = "vehicleIdList", description = "车辆ID列表", required = true, example = "[1,2,3]")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "批量删除成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量删除车辆成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车辆ID列表为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车辆ID列表不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> batchDelete(@RequestBody VehicleBatchDTO vehicleBatchDTO) {
        if (!vehicleService.batchDelete(vehicleBatchDTO)) {
            return JsonVO.fail("批量删除车辆失败");
        }
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.DELETE,
                vehicleBatchDTO.getVehicleIdList(), "批量删除车辆");
        return JsonVO.success(null);
    }

    /*
     * ===== 以下 4 个接口为来源模块 tms-j6-vehicle 的历史地址兼容入口 =====
     * 合并后能力已归一为 /vehicle/batch/delete、/vehicle/status、/vehicle/batch/assign，
     * 这里保留原路径（/vehicle/batchDelete、/vehicle/batchDisabled、/vehicle/batchEnabled、
     * /vehicle/manager/update），请求体与返回结构完全沿用，避免已有的直连调用失效。
     */

    /**
     * 兼容来源模块的 {@code POST /vehicle/batchDelete}。
     *
     * @param vehicleBatchDTO 车辆ID集合
     * @return 操作结果
     */
    @Hidden
    @Operation(summary = "批量删除车辆（兼容旧地址）", description = "等价于 /vehicle/batch/delete")
    @PostMapping("batchDelete")
    public JsonVO<Void> batchDeleteCompat(@RequestBody VehicleBatchDTO vehicleBatchDTO) {
        if (!vehicleService.batchDelete(vehicleBatchDTO)) {
            return JsonVO.fail("批量删除失败");
        }
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.DELETE,
                vehicleBatchDTO.getVehicleIdList(), "批量删除车辆");
        return JsonVO.success(null);
    }

    /**
     * 兼容来源模块的 {@code POST /vehicle/batchDisabled}。
     *
     * @param vehicleBatchDTO 车辆ID集合
     * @return 操作结果
     */
    @Hidden
    @Operation(summary = "批量禁用车辆（兼容旧地址）", description = "等价于 PUT /vehicle/status?disabledFlag=1")
    @PostMapping("batchDisabled")
    public JsonVO<Void> batchDisabledCompat(@RequestBody VehicleBatchDTO vehicleBatchDTO) {
        if (!vehicleService.batchDisabled(vehicleBatchDTO)) {
            return JsonVO.fail("批量禁用失败");
        }
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.ENABLE,
                vehicleBatchDTO.getVehicleIdList(), "停用车辆");
        return JsonVO.success(null);
    }

    /**
     * 兼容来源模块的 {@code POST /vehicle/batchEnabled}。
     *
     * @param vehicleBatchDTO 车辆ID集合
     * @return 操作结果
     */
    @Hidden
    @Operation(summary = "批量启用车辆（兼容旧地址）", description = "等价于 PUT /vehicle/status?disabledFlag=0")
    @PostMapping("batchEnabled")
    public JsonVO<Void> batchEnabledCompat(@RequestBody VehicleBatchDTO vehicleBatchDTO) {
        if (!vehicleService.batchEnabled(vehicleBatchDTO)) {
            return JsonVO.fail("批量启用失败");
        }
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.ENABLE,
                vehicleBatchDTO.getVehicleIdList(), "启用车辆");
        return JsonVO.success(null);
    }

    /**
     * 兼容来源模块的 {@code POST /vehicle/manager/update}。
     *
     * @param vehicleManagerUpdateDTO 批量修改负责人参数
     * @return 操作结果
     */
    @Hidden
    @Operation(summary = "批量修改车辆负责人（兼容旧地址）", description = "等价于 /vehicle/batch/assign")
    @PostMapping("manager/update")
    public JsonVO<Void> updateManagerCompat(@RequestBody VehicleManagerUpdateDTO vehicleManagerUpdateDTO) {
        if (!vehicleService.updateManager(vehicleManagerUpdateDTO)) {
            return JsonVO.fail("批量修改负责人失败");
        }
        operateRecorder.recordBatch(BillType.VEHICLE, OperateType.ASSIGN,
                vehicleManagerUpdateDTO.getVehicleIdList(), "批量分配负责人");
        return JsonVO.success(null);
    }

    /**
     * 解析逗号分隔的车辆ID串。
     * <p>
     * 兼容接口原有的 {@code vehicleIds=1,2,3} 传参方式；非法项直接忽略。
     * </p>
     *
     * @param vehicleIds 逗号分隔的车辆ID
     * @return 车辆ID集合
     */
    private List<Long> parseIds(String vehicleIds) {
        if (vehicleIds == null || vehicleIds.isBlank()) {
            return List.of();
        }
        return Arrays.stream(vehicleIds.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .map(Long::valueOf)
                .toList();
    }
}
