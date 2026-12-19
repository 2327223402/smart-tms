package com.zeroone.star.affairs.syslog.controller;

import com.zeroone.star.affairs.syslog.service.IDataTracerService;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.syslog.DataTracerAddDTO;
import com.zeroone.star.project.j6.syslog.DataTracerApis;
import com.zeroone.star.project.query.j6.syslog.DataTracerQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerDetailVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerTypeOptionsVO;
import com.zeroone.star.project.vo.j6.syslog.DataTracerVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 描述：单据操作记录（系统日志）接口实现
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@RestController
@Tag(name = "单据操作记录", description = "单据操作记录写入与查询接口")
public class DataTracerController implements DataTracerApis {

    /**
     * 操作记录不存在的业务状态码
     */
    private static final int DATA_NOT_EXIST = 20001;

    @Resource
    private IDataTracerService dataTracerService;

    @Override
    @Operation(summary = "分页查询单据操作记录",
            description = "车辆详情、挂车详情、司机详情、车队详情统一调用本接口，按单据类型 + 单据ID 过滤；"
                    + "单据类型与操作类型来源于数据字典，默认按记录ID倒序")
    @GetMapping("/data/tracer/log/query")
    public JsonVO<PageDTO<DataTracerVO>> queryOperateRecordPage(@ParameterObject DataTracerQuery query) {
        return JsonVO.success(dataTracerService.queryOperateRecordPage(query));
    }

    @Override
    @Operation(summary = "获取单据操作记录详情", description = "返回变更差异与变更前后对象，记录不存在时返回 20001")
    @Parameter(name = "dataTracerId", description = "操作记录主键", required = true, example = "1")
    @GetMapping("/data/tracer/extData/{dataTracerId}")
    public JsonVO<DataTracerDetailVO> queryOperateRecordDetail(
            @PathVariable("dataTracerId") Long dataTracerId) {
        DataTracerDetailVO detail = dataTracerService.queryOperateRecordDetail(dataTracerId);
        if (detail == null) {
            return JsonVO.create(null, DATA_NOT_EXIST, "单据操作记录不存在");
        }
        return JsonVO.success(detail);
    }

    @Override
    @Operation(summary = "查询单据类型与操作类型选项",
            description = "返回数据字典 dataTracerBillType / dataTracerOperateType / dataTracerOperatorType 的全部选项，"
                    + "前端下拉框直接使用，新增字典项无需改代码")
    @GetMapping("/data/tracer/type/options")
    public JsonVO<DataTracerTypeOptionsVO> queryTypeOptions() {
        return JsonVO.success(dataTracerService.queryTypeOptions());
    }

    @Override
    @Operation(summary = "新增单据操作记录",
            description = "业务服务在保存、更新、删除、审核成功后调用；单据类型名称、操作类型名称由服务端按数据字典翻译，"
                    + "操作人信息由服务端从登录凭证注入，写入异常不影响主业务")
    @PostMapping("/data/tracer/log/add")
    public JsonVO<String> saveOperateRecord(@Valid @RequestBody DataTracerAddDTO addDTO) {
        dataTracerService.saveOperateRecord(addDTO);
        return JsonVO.success("ok");
    }
}
