package com.zeroone.star.affairs.controller;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.zeroone.star.affairs.driver.convert.DriverBankConvertMapper;
import com.zeroone.star.affairs.driver.entity.DriverBank;
import com.zeroone.star.affairs.driver.service.IDriverBankService;
import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.project.dto.j6.driver.DriverBankAddDTO;
import com.zeroone.star.project.j6.driver.DriverBankApis;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.driver.DriverBankVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 描述：司机银行信息接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 穗韬
 * @version 1.0.0
 */
@RestController
@RequestMapping("/driver/bank")
@Tag(name = "司机管理", description = "司机管理接口")
@Validated
public class DriverFinanceController implements DriverBankApis {

    @Resource
    private IDriverBankService service;

    @Resource
    private DriverBankConvertMapper driverBankConvertMapper;

    @Resource
    private OperateRecorder operateRecorder;

    @PostMapping("add")
    @Operation(summary = "添加司机银行账号", description = "为指定司机新增一条银行账号信息，含银行类型、开户名、银行账号等")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "添加成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "添加司机银行账号成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":\"添加成功\"}"))),
            @ApiResponse(responseCode = "400", description = "司机ID、银行类型等必填字段缺失或校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"司机id不能为空\",\"data\":null}")))
    })
    @Override
    public JsonVO<String> addDriverBank(@Validated @RequestBody DriverBankAddDTO addDto) {
        // DTO -> DO
        DriverBank driverBank = driverBankConvertMapper.driverBankAddDTOToDriverBank(addDto);
        // bank_id 是 INPUT 策略（无自增），保存前必须显式生成主键
        driverBank.setBankId(IdWorker.getId());
        if (service.save(driverBank)) {
            // 银行账号添加成功后记录单据操作，单据为司机，司机ID取自入参
            operateRecorder.record(BillType.DRIVER, OperateType.BIND, addDto.getDriverId(),
                    "新增银行账号：" + addDto.getBankAccount());
            return JsonVO.success("添加成功");
        }
        return JsonVO.fail("添加失败");
    }

    @GetMapping("list")
    @Operation(summary = "获取司机银行卡列表名称", description = "根据司机ID查询该司机的银行账号列表")
    @Parameter(name = "id", description = "司机ID", required = true, example = "1")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "查询司机银行列表成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":[{\"driverName\":\"谢逊\",\"bankAccount\":\"102100099996\"}]}"))),
            @ApiResponse(responseCode = "400", description = "司机ID为空或司机不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "查询失败",
                                    value = "{\"code\":9999,\"message\":\"操作失败\",\"data\":null}")))
    })
    @Override
    public JsonVO<List<DriverBankVO>> queryDriverBankListById(String id) {
        return service.listByDriverId(id);
    }
}
