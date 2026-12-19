package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.vehicle.service.IVehicleManageService;
import com.zeroone.star.project.dto.j6.vehicle.VehicleAddDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleModifyDTO;
import com.zeroone.star.project.j6.vehicle.VehicleManageApis;
import com.zeroone.star.project.query.j6.vehicle.VehicleBusinessModeQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.VehicleVO;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 描述：车辆新增、修改、删除接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 会走位的土豆雷
 * @version 1.0.0
 */
@RestController
@Validated
@RequestMapping("/vehicle")
@Tag(name = "车辆管理", description = "车辆管理接口")
public class VehicleModifyController implements VehicleManageApis {

    @Resource
    private IVehicleManageService vehicleManageService;

    @Resource
    private OperateRecorder operateRecorder;

    @Override
    @Operation(summary = "添加车辆", description = "新增车辆档案（含基础信息、行驶证、道路运输证、挂靠信息、车主信息），保存后默认进入待审核状态")
    @PostMapping("/add-vehicle")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "新增成功，返回新增车辆的简要信息",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "添加车辆成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"vehicleId\":1,\"vehicleNumber\":\"豫C12345\",\"auditStatus\":1,\"auditStatusName\":\"待审核\",\"disabledFlag\":0,\"disabledFlagName\":\"启用\",\"vehicleType\":\"Q11\",\"businessMode\":1,\"businessModeName\":\"内管\",\"ownerType\":1,\"ownerTypeName\":\"个人\"}}"))),
            @ApiResponse(responseCode = "400", description = "车牌号已存在或参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车牌号不能为空\",\"data\":null}")))
    })
    public JsonVO<VehicleVO> addVehicle(@RequestBody @Validated VehicleAddDTO addDTO) {
        JsonVO<VehicleVO> result = JsonVO.success(vehicleManageService.addVehicle(addDTO));
        // 新增成功后按返回的车辆ID留一条操作记录，拿不到ID则跳过
        VehicleVO vehicle = result.getData();
        if (vehicle != null) {
            operateRecorder.record(BillType.VEHICLE, OperateType.ADD, vehicle.getVehicleId(),
                    "新增车辆：" + addDTO.getVehicleNumber());
        }
        return result;
    }

    @Override
    @Operation(summary = "修改车辆", description = "按车辆ID修改车辆档案，修改后重新进入待审核状态")
    @PutMapping("/modify-vehicle")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功，返回修改后车辆的简要信息",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改车辆成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"vehicleId\":1,\"vehicleNumber\":\"豫C12345\",\"auditStatus\":1,\"auditStatusName\":\"待审核\",\"disabledFlag\":0,\"disabledFlagName\":\"启用\",\"vehicleType\":\"Q11\",\"businessMode\":1,\"businessModeName\":\"内管\",\"ownerType\":1,\"ownerTypeName\":\"个人\"}}"))),
            @ApiResponse(responseCode = "400", description = "车辆不存在、车牌号重复或参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车辆ID不能为空\",\"data\":null}")))
    })
    public JsonVO<VehicleVO> modifyVehicle(@RequestBody @Validated VehicleModifyDTO modifyDTO) {
        JsonVO<VehicleVO> result = JsonVO.success(vehicleManageService.modifyVehicle(modifyDTO));
        // 车牌号优先取返回值，取不到时退回入参，仍为空则只记录修改动作
        String vehicleNumber = result.getData() == null
                ? modifyDTO.getVehicleNumber()
                : result.getData().getVehicleNumber();
        String content = vehicleNumber == null || vehicleNumber.isBlank()
                ? "修改车辆"
                : "修改车辆：" + vehicleNumber;
        operateRecorder.record(BillType.VEHICLE, OperateType.UPDATE, modifyDTO.getVehicleId(), content);
        return result;
    }

    @Override
    @Operation(summary = "修改经营方式", description = "单独修改车辆的经营方式（内管/挂靠等），不影响其他档案信息")
    @PutMapping("/modify-business-mode")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功，返回修改后车辆的简要信息",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改经营方式成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"vehicleId\":1,\"vehicleNumber\":\"豫C12345\",\"auditStatus\":1,\"businessMode\":2,\"businessModeName\":\"挂靠\"}}"))),
            @ApiResponse(responseCode = "400", description = "车辆不存在或参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车辆ID不能为空\",\"data\":null}")))
    })
    public JsonVO<VehicleVO> modifyBusinessMode(@Validated VehicleBusinessModeQuery query) {
        JsonVO<VehicleVO> result = JsonVO.success(vehicleManageService.modifyBusinessMode(query));
        operateRecorder.record(BillType.VEHICLE, OperateType.UPDATE, query.getVehicleId(), "修改经营方式");
        return result;
    }
}
