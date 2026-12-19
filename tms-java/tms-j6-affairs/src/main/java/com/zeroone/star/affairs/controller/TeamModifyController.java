package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.team.service.FleetService;
import com.zeroone.star.project.dto.j6.team.FleetAddDTO;
import com.zeroone.star.project.dto.j6.team.FleetAuditDTO;
import com.zeroone.star.project.dto.j6.team.FleetUpdateDTO;
import com.zeroone.star.project.j6.team.FleetApis;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 描述：车队新增、修改、删除接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 椰鱼粥.
 * @version 1.0.0
 */
@RestController
@RequestMapping("/team")
@Tag(name = "车队管理", description = "车队管理接口")
public class TeamModifyController implements FleetApis {

    @Resource
    private FleetService fleetService;

    @Resource
    private OperateRecorder operateRecorder;

    @Override
    @Operation(summary = "添加车队", description = "新增车队及其银行卡信息，车队名称、速记码必填")
    @PostMapping("/fleet/add")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "添加成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "添加车队成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车队名称或速记码为空等参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车队名称不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> addFleet(@RequestBody @Valid FleetAddDTO dto) {
        fleetService.addFleet(dto);
        // 新增车队接口未返回新车队ID（service 返回 void），无法确定业务单据，暂不记录操作记录
        return JsonVO.success(null);
    }

    @Override
    @Operation(summary = "修改车队", description = "根据车队ID修改车队及其银行卡信息，车队ID、版本号必填")
    @PutMapping("/fleet/update")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改车队成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车队ID或版本号为空等参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车队ID不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> updateFleet(@RequestBody @Valid FleetUpdateDTO dto) {
        fleetService.updateFleet(dto);
        operateRecorder.record(BillType.TEAM, OperateType.UPDATE, dto.getFleetId(),
                "修改车队：" + dto.getFleetName());
        return JsonVO.success(null);
    }

    @Override
    @Operation(summary = "审核车队（支持批量）", description = "批量审核车队，审核状态 2 为通过、3 为驳回")
    @PostMapping("/fleet/audit")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "审核成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "审核车队成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车队ID集合或审核状态为空、审核状态不合法",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"车队ID集合不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> auditFleet(@RequestBody @Valid FleetAuditDTO dto) {
        fleetService.modifyFleetAuditStatus(dto);
        // 审核状态 2 为通过、3 为驳回，批量审核时每个车队各留一条记录
        String auditResult = Integer.valueOf(2).equals(dto.getAuditStatus()) ? "通过" : "驳回";
        operateRecorder.recordBatch(BillType.TEAM, OperateType.AUDIT, dto.getFleetIdList(),
                "审核车队：" + auditResult);
        return JsonVO.success(null);
    }

}
