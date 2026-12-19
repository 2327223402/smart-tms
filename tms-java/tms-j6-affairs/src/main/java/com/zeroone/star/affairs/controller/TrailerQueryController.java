package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.trailer.service.ITrailerQueryService;
import com.zeroone.star.project.j6.bracket.BracketApis;
import com.zeroone.star.project.components.excel.ExcelComponent;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.bracket.BracketDetailDTO;
import com.zeroone.star.project.dto.bracket.BracketExportVO;
import com.zeroone.star.project.query.bracket.BracketQueryForm;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.bracket.BracketVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * <p>
 * 描述：挂车查询接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 岛
 * @version 1.0.0
 */
@RestController
@RequestMapping("/trailer")
@Tag(name = "挂车管理", description = "挂车管理接口")
@Validated
public class TrailerQueryController implements BracketApis {

    @Resource
    private ITrailerQueryService trailerQueryService;

    @Resource
    private ExcelComponent excelComponent;

    @PostMapping("page/query")
    @Operation(summary = "获取挂车列表（条件+分页）", description = "支持关键字（车牌号/创建人）、车牌号、型号、经营方式、审核状态、到期时间区间筛选，按页返回")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "分页查询挂车列表成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"pageIndex\":1,\"pageSize\":10,\"total\":100,\"pages\":10,\"rows\":[{\"bracketId\":6,\"bracketNo\":\"C**31\",\"type\":\"重型集装箱半挂车\",\"businessMode\":1,\"weight\":445.00,\"tonnage\":123.00,\"auditStatus\":2,\"managerId\":12,\"managerName\":\"蔡武\",\"createUserName\":\"智运\"}]}}"))),
            @ApiResponse(responseCode = "400", description = "分页参数或查询条件校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"页码最小值为1\",\"data\":null}")))
    })
    @Override
    public JsonVO<PageDTO<BracketVO>> queryPage(@RequestBody @Valid BracketQueryForm form) {
        PageDTO<BracketVO> pageDTO = trailerQueryService.queryPage(form);
        return JsonVO.success(pageDTO);
    }

    @GetMapping("detail/{bracketId}")
    @Operation(summary = "获取挂车详情", description = "按挂车ID查询详情，包含证件信息；不存在时返回错误提示")
    @Parameter(name = "bracketId", description = "挂车ID", required = true, example = "6")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "查询挂车详情成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"bracketId\":6,\"bracketNo\":\"C**31\",\"type\":\"重型集装箱半挂车\",\"businessMode\":1,\"weight\":445.00,\"tonnage\":123.00,\"auditStatus\":2,\"managerId\":12,\"managerName\":\"蔡武\",\"shorthandCode\":\"124\",\"nature\":\"公用\",\"owner\":\"张无忌\",\"ownerType\":1,\"vin\":\"C231\",\"plateColorCode\":2}}"))),
            @ApiResponse(responseCode = "400", description = "挂车不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "挂车不存在",
                                    value = "{\"code\":9999,\"message\":\"挂车不存在\",\"data\":null}")))
    })
    @Override
    public JsonVO<BracketDetailDTO> queryDetail(
            @Parameter(description = "挂车ID", required = true) @PathVariable("bracketId") Long bracketId) {
        BracketDetailDTO dto = trailerQueryService.queryDetail(bracketId);
        return dto == null ? JsonVO.fail("挂车不存在") : JsonVO.success(dto);
    }

    @GetMapping("export")
    @Operation(summary = "导出挂车", description = "沿用列表筛选条件（不分页），生成 Excel 文件流返回，浏览器直接下载")
    public void export(@Valid BracketQueryForm form, HttpServletResponse response) throws IOException {
        // 沿用列表条件的全量查询（不分页）
        List<BracketExportVO> list = trailerQueryService.queryForExport(form);
        if (list.isEmpty()) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":500,\"message\":\"无数据可导入\"}");
            return;
        }
        // 告诉浏览器：这是要下载的Excel
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("挂车列表", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition",
                "attachment;filename=\"" + fileName + ".xlsx\"; filename*=UTF-8''" + fileName + ".xlsx");
        // 用公共组件写Excel（内部处理分页签、关闭流）
        excelComponent.export("挂车列表", response.getOutputStream(), BracketExportVO.class, list);
    }
}
