package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.driver.convert.DriverAuditConvertMapper;
import com.zeroone.star.affairs.driver.entity.Driver;
import com.zeroone.star.affairs.driver.service.IDriverModifyService;
import com.zeroone.star.affairs.driver.service.IDriverService;
import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.project.dto.j6.driver.DriverAuditBatchDTO;
import com.zeroone.star.project.dto.j6.driver.DriverAuditDTO;
import com.zeroone.star.project.dto.driver.modify.DriverStatusDTO;
import com.zeroone.star.project.j6.driver.DriverAuditApis;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.driver.modify.DriverBatchResultVO;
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
 * 描述：司机审核、启停、负责人与经营方式维护接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 小笛筱
 * @version 1.0.0
 */
@RestController
@RequestMapping("/driver")
@Tag(name = "司机管理", description = "司机管理接口")
@Validated
public class DriverActionController implements DriverAuditApis {

    @Resource
    private IDriverService service;

    @Resource
    private IDriverModifyService driverModifyService;

    @Resource
    private OperateRecorder operateRecorder;

    @Resource
    private DriverAuditConvertMapper driverAuditConvertMapper;

    /**
     * 单条审核是 /driver/batch-audit 的单元素特例，文档中只保留支持批量的入口（接口保持可用）。
     */
    @Hidden
    @PostMapping("audit")
    @Operation(summary = "审核司机", description = "对单个司机进行审核，审核状态 2 为通过、3 为驳回，可附带审核备注")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "审核成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "审核司机成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":\"审核成功\"}"))),
            @ApiResponse(responseCode = "400", description = "司机ID或审核状态为空、审核状态不合法",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"司机id不能为空\",\"data\":null}")))
    })
    @Override
    public JsonVO<String> auditDriver(@Validated @RequestBody DriverAuditDTO auditDTO) {
        // DTO -> DO（只带 driverId、auditStatus、auditRemark）
        Driver driver = driverAuditConvertMapper.driverAuditDtoToDriver(auditDTO);
        if (service.updateById(driver)) {
            // 审核成功后记录单据操作：审核状态 2 通过、3 驳回
            String content = auditDTO.getAuditStatus() != null && auditDTO.getAuditStatus() == 3
                    ? "审核司机：驳回" : "审核司机：通过";
            operateRecorder.record(BillType.DRIVER, OperateType.AUDIT, auditDTO.getDriverId(), content);
            return JsonVO.success(auditDTO.getDriverId().toString());
        }
        return JsonVO.fail("审核失败");
    }

    @PostMapping("batch-audit")
    @Operation(summary = "审核司机（支持批量）", description = "对多个司机批量审核，审核状态 2 为通过、3 为驳回，可附带审核备注")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "批量审核成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "批量审核司机成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":\"批量审核成功\"}"))),
            @ApiResponse(responseCode = "400", description = "司机ID集合或审核状态为空、审核状态不合法",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"司机ID集合不能为空\",\"data\":null}")))
    })
    @Override
    public JsonVO<String> auditBatchDriver(@Validated @RequestBody DriverAuditBatchDTO auditBatchDTO) {
        List<Driver> drivers = driverAuditConvertMapper.driverAuditBatchDtoToDriverList(auditBatchDTO);
        if (drivers.isEmpty()) {
            return JsonVO.fail("司机ID集合不能为空");
        }
        // 审核是对已有司机记录做更新，源实现用的 saveBatch 会变成插入新行，
        // 这里按主键批量更新，避免产生重复司机数据
        if (service.updateBatchById(drivers)) {
            // 批量审核成功后按入参司机ID逐条记录
            String content = auditBatchDTO.getAuditStatus() != null && auditBatchDTO.getAuditStatus() == 3
                    ? "审核司机：驳回" : "审核司机：通过";
            operateRecorder.recordBatch(BillType.DRIVER, OperateType.AUDIT,
                    auditBatchDTO.getDriverIds(), content);
            return JsonVO.success("审核成功");
        }
        return JsonVO.fail("审核失败");
    }

    /**
     * 与 DriverModifyController 的 /driver/status/update 为同一 service 方法
     * （batchUpdateDriverStatus）的重复入口，文档中只保留后者（接口保持可用）。
     */
    @Hidden
    @PutMapping("status")
    @Operation(summary = "启/停用司机", description = "批量修改司机的启用状态，0 启用、1 禁用")
    @Parameter(name = "driverIds", description = "司机ID列表，逗号分隔", required = true, example = "10001,10002")
    @Parameter(name = "disabledFlag", description = "启用状态：0启用 1禁用", required = true, example = "1")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "操作成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "启/停用司机成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":\"操作成功\"}"))),
            @ApiResponse(responseCode = "400", description = "司机ID列表为空、启用状态不合法或司机不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "操作失败",
                                    value = "{\"code\":9995,\"message\":\"司机ID列表不能为空\",\"data\":null}")))
    })
    public JsonVO<String> changeDriverStatus(@RequestParam String driverIds,
                                             @RequestParam Integer disabledFlag) {
        // 解析司机ID列表
        List<Long> idList = Arrays.stream(driverIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::valueOf)
                .toList();
        if (idList.isEmpty()) {
            return JsonVO.fail("司机ID列表不能为空");
        }
        // disabledFlag：0启用 1禁用，转换为 t_driver.status：1激活 2禁用
        int status = (disabledFlag != null && disabledFlag == 1) ? 2 : 1;

        DriverStatusDTO statusDTO = new DriverStatusDTO();
        statusDTO.setDriverIdList(idList);
        statusDTO.setStatus(status);

        DriverBatchResultVO result = driverModifyService.batchUpdateDriverStatus(statusDTO);
        // 状态修改成功后按入参司机ID逐条记录，status 2 为禁用
        if (result != null && result.getSuccessCount() != null && result.getSuccessCount() > 0) {
            operateRecorder.recordBatch(BillType.DRIVER, OperateType.ENABLE, idList,
                    status == 2 ? "停用司机" : "启用司机");
        }
        return JsonVO.success("操作成功");
    }
}
