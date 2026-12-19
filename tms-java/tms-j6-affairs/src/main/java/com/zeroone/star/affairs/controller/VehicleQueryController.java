package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.vehicle.service.VehicleQueryService;
import com.zeroone.star.project.components.excel.ExcelComponent;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleExcelDTO;
import com.zeroone.star.project.j6.vehicle.VehicleQueryApis;
import com.zeroone.star.project.query.j6.vehicle.VehiclePageQuery;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * <p>
 * 描述：车辆查询接口
 * </p>
 * <p>
 * 迁移说明：业务实现来自 vehicle 服务的车辆查询逻辑，接口路径
 * {@code /vehicle/page/query}、{@code /vehicle/detail/{id}}、
 * {@code /vehicle/page/export} 与返回结构保持不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Guuuy
 * @version 1.0.0
 */
@RestController
@RequestMapping("/vehicle")
@Validated
@Tag(name = "车辆管理", description = "车辆管理接口")
public class VehicleQueryController implements VehicleQueryApis {

    /**
     * 导出文件名中的时间戳格式，与原实现一致。
     */
    private static final DateTimeFormatter FILE_NAME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Resource(name = "vehicleQueryServiceImpl")
    private VehicleQueryService vehicleQueryService;

    @Resource
    private ExcelComponent excelComponent;

    @Override
    @Operation(summary = "获取车辆列表（条件+分页）", description = "按审核状态、经营方式、创建时间等条件分页查询车辆列表")
    @PostMapping("page/query")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "分页查询车辆信息成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"pageIndex\":1,\"pageSize\":10,\"total\":100,\"pages\":10,\"rows\":[{\"vehicleId\":1,\"enterpriseId\":1,\"businessMode\":1,\"shorthand\":\"YCB12345\",\"vehicleNumber\":\"豫C12345\",\"vehicleType\":\"Q11\",\"owner\":\"张三\",\"vin\":\"LSVAA123456789012\",\"auditStatus\":1,\"disabledFlag\":0,\"deletedFlag\":false}]}}"))),
            @ApiResponse(responseCode = "400", description = "分页参数或查询条件校验失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "参数校验失败",
                                    value = "{\"code\":9995,\"message\":\"页码最小值为1\",\"data\":null}")))
    })
    public JsonVO<PageDTO<VehicleDTO>> queryVehiclePage(@RequestBody VehiclePageQuery query) {
        PageDTO<VehicleDTO> pageVehicle = vehicleQueryService.queryPage(query);
        return JsonVO.success(pageVehicle);
    }

    @Override
    @Operation(summary = "获取车辆详情", description = "根据车辆ID查询车辆详情")
    @GetMapping("detail/{id}")
    @Parameter(name = "id", description = "车辆ID", required = true, example = "1")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "成功响应", summary = "查询车辆详情成功",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":{\"vehicleId\":1,\"enterpriseId\":1,\"businessMode\":1,\"shorthand\":\"YCB12345\",\"vehicleNumber\":\"豫C12345\",\"vehicleType\":\"Q11\",\"owner\":\"张三\",\"vin\":\"LSVAA123456789012\",\"auditStatus\":1,\"disabledFlag\":0,\"deletedFlag\":false}}"))),
            @ApiResponse(responseCode = "400", description = "车辆不存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "失败响应", summary = "车辆不存在",
                                    value = "{\"code\":9999,\"message\":\"车辆不存在\",\"data\":null}")))
    })
    public JsonVO<VehicleDTO> queryById(@PathVariable Long id) {
        VehicleDTO vehicleDTO = vehicleQueryService.queryById(id);
        if (vehicleDTO == null) {
            return JsonVO.fail("车辆不存在");
        }
        return JsonVO.success(vehicleDTO);
    }

    @Override
    @Operation(summary = "导出车辆", description = "按查询条件导出车辆信息 Excel 文件")
    @PostMapping(value = "page/export", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> export(@RequestBody VehiclePageQuery query) {
        String sheetName = "车辆信息";
        PageDTO<VehicleExcelDTO> exportResult = vehicleQueryService.export(query);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] byteArray = null;
        try {
            excelComponent.export(sheetName, byteArrayOutputStream, VehicleExcelDTO.class, exportResult.getRows());
        } catch (IOException e) {
            throw new IllegalStateException("导出车辆信息失败", e);
        } finally {
            if (byteArrayOutputStream != null) {
                byteArray = byteArrayOutputStream.toByteArray();
                try {
                    byteArrayOutputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        HttpHeaders httpHeaders = new HttpHeaders();
        String fileName = "vehicle-info-"
                + LocalDateTime.now().format(FILE_NAME_FORMATTER) + ".xlsx";
        httpHeaders.setContentDispositionFormData("attachment", fileName);
        httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        return new ResponseEntity<>(byteArray, httpHeaders, HttpStatus.CREATED);
    }
}
