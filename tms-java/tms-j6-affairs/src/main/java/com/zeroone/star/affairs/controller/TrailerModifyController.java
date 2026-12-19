package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.trailer.service.ITrailerService;
import com.zeroone.star.project.dto.j6.trailer.TrailerAddDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerBusinessModeDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerModifyDTO;
import com.zeroone.star.project.exception.ParamFormatException;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.trailer.TrailerVO;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 描述：挂车新增、修改、删除接口
 * </p>
 * <p>
 * 迁移说明：本控制器的 3 个入口（{@code /trailer/save}、{@code /trailer/update}、
 * {@code /trailer/business-mode}）在原模块中只是占位方法，真正的业务逻辑来自
 * tms-j6-trailer 的 {@code TrailerActionController}。迁移后两者合并到同一套
 * {@link ITrailerService} 实现：本控制器保留原有「表单参数」形式的路由不变，
 * 内部转换为 DTO 后调用服务层，避免同一业务存在两份实现。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 哦
 * @version 1.0.0
 */
@RestController
@RequestMapping("/trailer")
@Validated
@Tag(name = "挂车管理", description = "挂车管理接口")
public class TrailerModifyController {

    @Resource
    private ITrailerService trailerService;

    /**
     * 单据操作记录
     */
    @Resource
    private OperateRecorder operateRecorder;

    @Operation(summary = "添加挂车", description = "新增挂车档案，保存后默认进入待审核状态")
    @PostMapping("save")
    @Parameter(name = "bracketNo", description = "挂车车牌号", required = true, example = "豫C8888挂")
    @Parameter(name = "type", description = "车辆型号", example = "重型集装箱半挂车")
    @Parameter(name = "businessMode", description = "经营方式：1内管 2挂靠 3外派", required = true, example = "1")
    @Parameter(name = "managerId", description = "负责人ID，不选负责人时可不传（前端传来的 NaN/空值按未传处理）", example = "12")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "新增成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "新增挂车成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "车牌号或经营方式为空等参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"挂车车牌号不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> saveTrailer(@RequestParam String bracketNo,
                                    @RequestParam(required = false) String type,
                                    @RequestParam Integer businessMode,
                                    @RequestParam(required = false) String managerId) {
        TrailerAddDTO addDTO = new TrailerAddDTO();
        addDTO.setTrailerPlateNumber(bracketNo);
        addDTO.setVehicleType(type);
        addDTO.setBusinessMode(businessMode);
        addDTO.setManagerId(parseOptionalManagerId(managerId));
        TrailerVO trailerVO = trailerService.addTrailer(addDTO);
        if (trailerVO != null) {
            operateRecorder.record(BillType.TRAILER, OperateType.ADD, trailerVO.getTrailerId(),
                    "新增挂车：" + bracketNo);
        }
        return JsonVO.success(null);
    }

    @Operation(summary = "修改挂车", description = "按挂车ID修改挂车档案，修改后重新进入待审核状态")
    @PostMapping("update")
    @Parameter(name = "bracketId", description = "挂车ID", required = true, example = "6")
    @Parameter(name = "bracketNo", description = "挂车车牌号", example = "豫C8888挂")
    @Parameter(name = "type", description = "车辆型号", example = "重型集装箱半挂车")
    @Parameter(name = "businessMode", description = "经营方式：1内管 2挂靠 3外派", example = "2")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改挂车成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "挂车ID为空或挂车不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"挂车ID不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> updateTrailer(@RequestParam Long bracketId,
                                      @RequestParam(required = false) String bracketNo,
                                      @RequestParam(required = false) String type,
                                      @RequestParam(required = false) Integer businessMode) {
        TrailerModifyDTO modifyDTO = new TrailerModifyDTO();
        modifyDTO.setTrailerId(bracketId);
        modifyDTO.setTrailerPlateNumber(bracketNo);
        modifyDTO.setVehicleType(type);
        modifyDTO.setBusinessMode(businessMode);
        TrailerVO trailerVO = trailerService.modifyTrailer(modifyDTO);
        if (trailerVO != null) {
            operateRecorder.record(BillType.TRAILER, OperateType.UPDATE, trailerVO.getTrailerId(),
                    "修改挂车：" + trailerVO.getTrailerPlateNumber());
        }
        return JsonVO.success(null);
    }

    @Operation(summary = "修改经营方式", description = "单独修改挂车的经营方式：1内管 2挂靠 3外派，不影响其他档案信息")
    @PostMapping("business-mode")
    @Parameter(name = "bracketId", description = "挂车ID", required = true, example = "6")
    @Parameter(name = "businessMode", description = "经营方式：1内管 2挂靠 3外派", required = true, example = "2")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改挂车经营方式成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "挂车ID或经营方式为空、挂车不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"挂车ID不能为空\",\"data\":null}")))
    })
    public JsonVO<Void> updateBusinessMode(@RequestParam Long bracketId,
                                           @RequestParam Integer businessMode) {
        TrailerBusinessModeDTO businessModeDTO = new TrailerBusinessModeDTO();
        businessModeDTO.setTrailerIds(List.of(bracketId));
        businessModeDTO.setBusinessMode(businessMode);
        boolean success = trailerService.modifyBusinessMode(businessModeDTO);
        if (success) {
            operateRecorder.recordBatch(BillType.TRAILER, OperateType.UPDATE,
                    businessModeDTO.getTrailerIds(), "修改经营方式");
        }
        return success ? JsonVO.success(null) : JsonVO.fail("修改经营方式失败");
    }

    /**
     * 解析可选的负责人ID。
     * <p>前端未选择负责人时，可能把 JavaScript 的 {@code NaN}、{@code null}、{@code undefined}
     * 直接序列化成字符串提交（实测「新增挂车」收到 {@code managerId=NaN}）。这些值都表示
     * 「没有值」，按未传处理；其余非数字仍按参数格式错误返回 9995，不再兜底成 9994。</p>
     *
     * @param raw 原始参数值
     * @return 负责人ID；未传或为 JS 空值时返回 {@code null}
     */
    private static Long parseOptionalManagerId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim();
        if ("NaN".equalsIgnoreCase(value)
                || "null".equalsIgnoreCase(value)
                || "undefined".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new ParamFormatException("[managerId]参数格式不正确");
        }
    }
}
