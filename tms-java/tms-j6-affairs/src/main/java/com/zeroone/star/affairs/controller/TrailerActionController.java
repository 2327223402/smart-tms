package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.trailer.service.ITrailerService;
import com.zeroone.star.project.dto.j6.trailer.TrailerActionResult;
import com.zeroone.star.project.dto.j6.trailer.TrailerAddDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAssignDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAuditDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerBusinessModeDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerIdsDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerModifyDTO;
import com.zeroone.star.project.j6.trailer.TrailerActionApis;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.trailer.TrailerVO;
import io.swagger.v3.oas.annotations.Hidden;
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

import java.util.Objects;

/**
 * <p>
 * 描述：挂车审核、负责人与经营方式维护接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@RestController
@RequestMapping("/trailer")
@Tag(name = "挂车管理", description = "挂车管理接口")
public class TrailerActionController implements TrailerActionApis {

    @Resource
    private ITrailerService trailerService;

    /**
     * 单据操作记录
     */
    @Resource
    private OperateRecorder operateRecorder;

    @Operation(summary = "审核挂车（支持批量）", description = "对多个挂车批量审核，审核状态 2 为通过、3 为驳回，可附带审核备注")
    @PostMapping("batch/audit")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "批量审核成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量审核挂车成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "挂车ID列表或审核状态为空、审核状态不合法",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"挂车ID列表不能为空\",\"data\":null}")))
    })
    @Override
    public JsonVO<Void> batchAudit(@Validated @RequestBody TrailerAuditDTO trailerAuditDTO) {
        TrailerActionResult result = trailerService.batchAudit(trailerAuditDTO);
        if (result.isSuccess()) {
            String auditResult = Objects.equals(trailerAuditDTO.getTrailerAuditStatus(), 2) ? "通过" : "驳回";
            operateRecorder.recordBatch(BillType.TRAILER, OperateType.AUDIT,
                    trailerAuditDTO.getTrailerIds(), "审核挂车：" + auditResult);
        }
        return toJsonVO(result);
    }

    @Operation(summary = "分配负责人（支持批量）", description = "为多个挂车批量设置负责人")
    @PostMapping("batch/assign")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "批量分配成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量分配负责人成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "挂车ID列表或负责人ID为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"负责人ID不能为空\",\"data\":null}")))
    })
    @Override
    public JsonVO<Void> batchAssign(@Validated @RequestBody TrailerAssignDTO trailerAssignDTO) {
        TrailerActionResult result = trailerService.batchAssign(trailerAssignDTO);
        if (result.isSuccess()) {
            operateRecorder.recordBatch(BillType.TRAILER, OperateType.ASSIGN,
                    trailerAssignDTO.getTrailerIds(),
                    "分配负责人：负责人ID " + trailerAssignDTO.getManagerId());
        }
        return toJsonVO(result);
    }

    @Operation(summary = "删除挂车（支持批量）", description = "按挂车ID列表批量删除挂车")
    @PostMapping("batch/delete")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "批量删除成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量删除挂车成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "挂车ID列表为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"挂车ID列表不能为空\",\"data\":null}")))
    })
    @Override
    public JsonVO<Void> batchDelete(@Validated @RequestBody TrailerIdsDTO trailerIdsDTO) {
        TrailerActionResult result = trailerService.batchDelete(trailerIdsDTO);
        if (result.isSuccess()) {
            operateRecorder.recordBatch(BillType.TRAILER, OperateType.DELETE,
                    trailerIdsDTO.getTrailerIds(), "删除挂车");
        }
        return toJsonVO(result);
    }

    /**
     * 与 TrailerModifyController 的 /trailer/save 为同一 service 方法的重复入口
     * （来源模块的原地址 /bracket/action/add-trailer），文档中只保留后者，接口保持可用。
     */
    @Hidden
    @Operation(summary = "添加挂车", description = "新增挂车档案，保存后默认进入待审核状态")
    @PostMapping("add-trailer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "新增成功，返回新增挂车的档案信息",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "新增挂车成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"trailerId\":1,\"auditStatus\":1,\"trailerPlateNumber\":\"豫C8888挂\",\"businessMode\":1}}"))),
            @ApiResponse(responseCode = "400", description = "车牌号或经营方式为空等参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"挂车车牌号不能为空\",\"data\":null}")))
    })
    @Override
    public JsonVO<TrailerVO> addTrailer(@Validated @RequestBody TrailerAddDTO addDTO) {
        TrailerVO trailerVO = trailerService.addTrailer(addDTO);
        if (trailerVO != null) {
            operateRecorder.record(BillType.TRAILER, OperateType.ADD, trailerVO.getTrailerId(),
                    "新增挂车：" + addDTO.getTrailerPlateNumber());
        }
        return JsonVO.success(trailerVO);
    }

    /**
     * 与 TrailerModifyController 的 /trailer/update 为同一 service 方法的重复入口
     * （来源模块的原地址 /bracket/action/modify-trailer），文档中只保留后者，接口保持可用。
     */
    @Hidden
    @Operation(summary = "修改挂车", description = "按挂车ID修改挂车档案，修改后重新进入待审核状态")
    @PutMapping("modify-trailer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功，返回修改后的挂车档案信息",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改挂车成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"trailerId\":1,\"auditStatus\":1,\"trailerPlateNumber\":\"豫C8888挂\",\"businessMode\":1}}"))),
            @ApiResponse(responseCode = "400", description = "挂车ID为空或挂车不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "挂车不存在",
                                    value = "{\"code\":9999,\"message\":\"挂车不存在\",\"data\":null}")))
    })
    @Override
    public JsonVO<TrailerVO> modifyTrailer(@Validated @RequestBody TrailerModifyDTO modifyDTO) {
        TrailerVO trailerVO = trailerService.modifyTrailer(modifyDTO);
        if (trailerVO != null) {
            operateRecorder.record(BillType.TRAILER, OperateType.UPDATE, trailerVO.getTrailerId(),
                    "修改挂车：" + trailerVO.getTrailerPlateNumber());
        }
        return JsonVO.success(trailerVO);
    }

    /**
     * 与 TrailerModifyController 的 /trailer/business-mode 为同一 service 方法的重复入口
     * （来源模块的原地址 /bracket/action/modify-business-mode），文档中只保留后者，接口保持可用。
     */
    @Hidden
    @Operation(summary = "修改经营方式", description = "批量修改挂车的经营方式：1内管 2挂靠 3外派，不影响其他档案信息")
    @PutMapping("modify-business-mode")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "修改挂车经营方式成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "400", description = "挂车ID列表或经营方式为空",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "修改失败",
                                    value = "{\"code\":9999,\"message\":\"修改经营方式失败\",\"data\":null}")))
    })
    @Override
    public JsonVO<Void> modifyBusinessMode(@Validated @RequestBody TrailerBusinessModeDTO businessModeDTO) {
        boolean success = trailerService.modifyBusinessMode(businessModeDTO);
        if (success) {
            operateRecorder.recordBatch(BillType.TRAILER, OperateType.UPDATE,
                    businessModeDTO.getTrailerIds(), "修改经营方式");
        }
        return success ? JsonVO.success(null) : JsonVO.fail("修改经营方式失败");
    }

    /**
     * 把业务结果转换为统一响应。失败时带上失败原因，便于前端提示。
     *
     * @param result 批量操作结果
     * @return 统一响应
     */
    private JsonVO<Void> toJsonVO(TrailerActionResult result) {
        return result.isSuccess() ? JsonVO.success(null) : JsonVO.fail(result.getMessage());
    }
}
