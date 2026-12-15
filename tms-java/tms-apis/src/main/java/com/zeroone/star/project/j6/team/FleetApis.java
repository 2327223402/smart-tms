package com.zeroone.star.project.j6.team;

import com.zeroone.star.project.dto.j6.team.FleetAddDTO;
import com.zeroone.star.project.dto.j6.team.FleetAuditDTO;
import com.zeroone.star.project.dto.j6.team.FleetUpdateDTO;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * <p>
 * 描述：车队管理接口定义
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@Tag(name = "车队管理", description = "车队管理接口")
public interface FleetApis {
    @Operation(summary = "添加车队", description = "新增车队及其银行卡信息")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "添加成功",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "成功响应",
                                    summary = "添加车队成功示例",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"
                            )
                    )
            )
    })
    @PostMapping("/fleet/add")
    JsonVO<Void> addFleet(@RequestBody @Valid FleetAddDTO dto);

    @Operation(summary = "修改车队", description = "根据车队ID修改车队及其银行卡信息")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "修改成功",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "成功响应",
                                    summary = "修改车队成功示例",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"
                            )
                    )
            )
    })
    @PutMapping("/fleet/update")
    JsonVO<Void> updateFleet(@RequestBody @Valid FleetUpdateDTO dto);

    @Operation(summary = "审核车队", description = "批量审核车队，审核状态2为通过、3为驳回")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "审核成功",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "成功响应",
                                    summary = "审核车队成功示例",
                                    value = "{\"code\":10000,\"message\":\"操作成功\",\"data\":null}"
                            )
                    )
            )
    })
    @PostMapping("/fleet/audit")
    JsonVO<Void> auditFleet(@RequestBody @Valid FleetAuditDTO dto);
}
