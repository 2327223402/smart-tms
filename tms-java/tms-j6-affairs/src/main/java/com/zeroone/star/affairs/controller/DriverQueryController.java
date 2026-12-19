package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.driver.service.IDriverQueryService;
import com.zeroone.star.project.components.excel.ExcelComponent;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.driver.DriverDTO;
import com.zeroone.star.project.dto.j6.driver.DriverExcelDTO;
import com.zeroone.star.project.j6.driver.DriverQueryApis;
import com.zeroone.star.project.query.j6.driver.DriverPageQuery;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * <p>
 * 描述：司机查询接口（列表 / 详情 / 导出）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@RestController
@RequestMapping("/driver")
@Tag(name = "司机管理", description = "司机管理接口")
public class DriverQueryController implements DriverQueryApis {

    @Resource
    private IDriverQueryService driverQueryService;

    @Resource
    private ExcelComponent excelComponent;

    @Override
    @Operation(summary = "获取司机列表（条件+分页）", description = "按司机姓名、手机号、身份证号、经营方式、审核状态、状态、创建人等条件分页查询司机")
    @PostMapping("page/query")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "分页查询司机列表成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"pageIndex\":1,\"pageSize\":15,\"total\":5,\"pages\":1,\"rows\":[{\"driverId\":1,\"driverName\":\"张三\",\"telephone\":\"13800138000\",\"businessMode\":1,\"businessModeName\":\"内管\",\"auditStatus\":1,\"auditStatusName\":\"待审核\",\"status\":1,\"statusName\":\"启用\",\"vehicleCount\":0}]}}"))),
            @ApiResponse(responseCode = "400", description = "参数校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"页码最小值为1\",\"data\":null}")))
    })
    public JsonVO<PageDTO<DriverDTO>> queryDriverPage(@RequestBody DriverPageQuery query) {
        return JsonVO.success(driverQueryService.queryDriverPage(query));
    }

    @Override
    @Operation(summary = "获取司机详情", description = "根据司机ID查询司机档案详情")
    @GetMapping("detail/{driverId}")
    @Parameter(name = "driverId", description = "司机ID", required = true, example = "1")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "查询司机详情成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"driverId\":1,\"driverName\":\"张三\",\"telephone\":\"13800138000\",\"businessMode\":1,\"businessModeName\":\"内管\",\"gender\":1,\"auditStatusName\":\"待审核\",\"statusName\":\"启用\"}}"))),
            @ApiResponse(responseCode = "400", description = "司机不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "司机不存在",
                                    value = "{\"code\":9999,\"message\":\"司机不存在\",\"data\":null}")))
    })
    public JsonVO<DriverDTO> queryDriverDetail(@PathVariable Long driverId) {
        return JsonVO.success(driverQueryService.queryDriverDetail(driverId));
    }

    @Override
    @Operation(summary = "导出司机", description = "沿用司机列表筛选条件（不分页），生成 Excel 文件流返回，浏览器直接下载")
    @GetMapping("export")
    public void export(DriverPageQuery query, HttpServletResponse response) {
        List<DriverExcelDTO> rows = driverQueryService.export(query);

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            excelComponent.export("司机", buffer, DriverExcelDTO.class, rows);
        } catch (IOException e) {
            throw new IllegalStateException("导出司机信息失败", e);
        }

        String fileName = URLEncoder.encode("司机信息", StandardCharsets.UTF_8).replace("+", "%20");
        response.reset();
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        try (ServletOutputStream outputStream = response.getOutputStream()) {
            outputStream.write(buffer.toByteArray());
            outputStream.flush();
        } catch (IOException e) {
            throw new IllegalStateException("导出司机信息失败", e);
        }
    }
}