package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.driver.service.IDriverModifyService;
import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.project.j6.driver.modify.DriverModifyApis;
import com.zeroone.star.project.dto.driver.modify.DriverAddDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBatchDeleteDTO;
import com.zeroone.star.project.dto.driver.modify.DriverBusinessModeDTO;
import com.zeroone.star.project.dto.driver.modify.DriverManagerDTO;
import com.zeroone.star.project.dto.driver.modify.DriverStatusDTO;
import com.zeroone.star.project.dto.driver.modify.DriverUpdateDTO;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.driver.modify.DriverBatchResultVO;
import com.zeroone.star.project.vo.driver.modify.DriverModifyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 描述：司机新增、修改、删除接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@RestController
@RequestMapping("/driver")
@Tag(name = "司机管理", description = "司机管理接口")
public class DriverModifyController implements DriverModifyApis {

    @Resource
    private IDriverModifyService driverModifyService;

    @Resource
    private OperateRecorder operateRecorder;

    @Override
    @Operation(summary = "添加司机", description = "新增司机档案，保存后进入待审核状态")
    @PostMapping("/save")
    public JsonVO<DriverModifyVO> addDriver(@Valid @RequestBody DriverAddDTO addDTO) {
        JsonVO<DriverModifyVO> result = JsonVO.success(driverModifyService.addDriver(addDTO));
        // 新增成功后记录单据操作，司机ID取自返回结果
        DriverModifyVO data = result.getData();
        operateRecorder.record(BillType.DRIVER, OperateType.ADD,
                data == null ? null : data.getDriverId(), "新增司机：" + addDTO.getDriverName());
        return result;
    }

    @Override
    @Operation(summary = "修改司机", description = "修改司机档案，关键信息变更后重新进入待审核状态")
    @PostMapping("/update")
    public JsonVO<DriverModifyVO> updateDriver(@Valid @RequestBody DriverUpdateDTO updateDTO) {
        JsonVO<DriverModifyVO> result = JsonVO.success(driverModifyService.updateDriver(updateDTO));
        // 修改成功后记录单据操作，司机ID取自入参
        operateRecorder.record(BillType.DRIVER, OperateType.UPDATE, updateDTO.getDriverId(),
                "修改司机：" + updateDTO.getDriverName());
        return result;
    }

    @Override
    @Operation(summary = "删除司机（支持批量）", description = "批量逻辑删除司机档案，存在业务关联的司机不会被删除")
    @PostMapping("/batch/delete")
    public JsonVO<DriverBatchResultVO> batchDeleteDriver(@Valid @RequestBody DriverBatchDeleteDTO deleteDTO) {
        JsonVO<DriverBatchResultVO> result = JsonVO.success(driverModifyService.batchDeleteDriver(deleteDTO));
        // 批量删除成功后按入参司机ID逐条记录（服务层未返回成功ID明细）
        DriverBatchResultVO data = result.getData();
        if (data != null && data.getSuccessCount() != null && data.getSuccessCount() > 0) {
            operateRecorder.recordBatch(BillType.DRIVER, OperateType.DELETE,
                    deleteDTO.getDriverIdList(), "删除司机");
        }
        return result;
    }

    @Override
    @Operation(summary = "修改经营方式", description = "修改司机的经营方式：1内管车 2挂靠车 3外派车")
    @PostMapping("/businessMode/update")
    public JsonVO<DriverBatchResultVO> updateDriverBusinessMode(@Valid @RequestBody DriverBusinessModeDTO updateDTO) {
        JsonVO<DriverBatchResultVO> result = JsonVO.success(driverModifyService.updateDriverBusinessMode(updateDTO));
        // 经营方式修改成功后记录单据操作
        DriverBatchResultVO data = result.getData();
        if (data != null && data.getSuccessCount() != null && data.getSuccessCount() > 0) {
            operateRecorder.record(BillType.DRIVER, OperateType.UPDATE, updateDTO.getDriverId(), "修改经营方式");
        }
        return result;
    }

    @Override
    @Operation(summary = "分配负责人（支持批量）", description = "为选中的司机批量设置负责人，负责人ID为空时清除负责人")
    @PostMapping("/manager/update")
    public JsonVO<DriverBatchResultVO> batchUpdateDriverManager(@Valid @RequestBody DriverManagerDTO updateDTO) {
        JsonVO<DriverBatchResultVO> result = JsonVO.success(driverModifyService.batchUpdateDriverManager(updateDTO));
        // 负责人修改成功后按入参司机ID逐条记录，负责人为空表示清除
        DriverBatchResultVO data = result.getData();
        if (data != null && data.getSuccessCount() != null && data.getSuccessCount() > 0) {
            operateRecorder.recordBatch(BillType.DRIVER, OperateType.ASSIGN, updateDTO.getDriverIdList(),
                    updateDTO.getManagerId() == null ? "清除负责人" : "分配负责人：" + updateDTO.getManagerId());
        }
        return result;
    }

    @Override
    @Operation(summary = "启/禁用司机（支持批量）", description = "批量修改司机的启用状态：1激活 2禁用，仅对未删除且属于当前企业的司机生效")
    @PostMapping("/status/update")
    public JsonVO<DriverBatchResultVO> batchUpdateDriverStatus(@Valid @RequestBody DriverStatusDTO statusDTO) {
        JsonVO<DriverBatchResultVO> result = JsonVO.success(driverModifyService.batchUpdateDriverStatus(statusDTO));
        // 状态修改成功后按入参司机ID逐条记录：1激活(启用) 2禁用(停用)
        DriverBatchResultVO data = result.getData();
        if (data != null && data.getSuccessCount() != null && data.getSuccessCount() > 0) {
            String content = statusDTO.getStatus() != null && statusDTO.getStatus() == 2 ? "停用司机" : "启用司机";
            operateRecorder.recordBatch(BillType.DRIVER, OperateType.ENABLE, statusDTO.getDriverIdList(), content);
        }
        return result;
    }
}
