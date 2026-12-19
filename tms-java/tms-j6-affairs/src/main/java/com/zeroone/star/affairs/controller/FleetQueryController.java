package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.team.service.FleetQueryService;
import com.zeroone.star.affairs.team.support.TeamUserContext;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.j6.team.FleetQueryApis;
import com.zeroone.star.project.query.j6.team.FleetPageQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.team.FleetDetailVO;
import com.zeroone.star.project.vo.j6.team.FleetListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * <p>
 * 描述：车队查询控制器
 * </p>
 * <p>
 * 迁移说明：由 team 服务迁入，接口路径、参数校验、企业隔离与错误状态
 * （400/401/403/404）保持与原实现一致。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author nono
 * @version 1.0.0
 */
@RestController
@RequestMapping("/team/fleet")
@Tag(name = "车队管理", description = "车队管理接口")
public class FleetQueryController implements FleetQueryApis {

    private final FleetQueryService fleetQueryService;
    private final TeamUserContext userContext;

    public FleetQueryController(FleetQueryService fleetQueryService,
                                TeamUserContext userContext) {
        this.fleetQueryService = fleetQueryService;
        this.userContext = userContext;
    }

    /**
     * 分页查询当前企业下的车队列表。
     *
     * @param query 前端传入的筛选条件、页码和每页条数
     * @return 包含分页信息和车队摘要的统一响应
     */
    @Override
    @GetMapping("/page")
    @Operation(
            summary = "获取车队列表（条件+分页）",
            description = "按当前登录用户所属企业分页查询车队，默认第 1 页，每页 15 条。",
            parameters = {
                    @Parameter(name = "pageIndex", in = ParameterIn.QUERY,
                            description = "查询页码，从 1 开始，省略时为 1",
                            schema = @Schema(type = "integer", format = "int64",
                                    minimum = "1", defaultValue = "1", example = "1")),
                    @Parameter(name = "pageSize", in = ParameterIn.QUERY,
                            description = "每页条数，省略时为 15",
                            schema = @Schema(type = "integer", format = "int64",
                                    minimum = "1", defaultValue = "15", example = "15"))
            }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功返回车队分页列表",
                    useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "分页或筛选参数不合法"),
            @ApiResponse(responseCode = "401", description = "未登录或登录凭证无效"),
            @ApiResponse(responseCode = "403", description = "登录信息缺少有效的企业 ID")
    })
    public JsonVO<PageDTO<FleetListVO>> queryFleetPage(
            @Valid @ParameterObject @ModelAttribute FleetPageQuery query) {

        // 企业 ID 来自登录信息。
        UserDTO user = userContext.requireCurrentUser();

        try {
            return JsonVO.success(
                    fleetQueryService.findPage(query, user.getEnterpriseId()));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 根据车队 ID 查询车队详情。
     *
     * @param fleetId 前端从列表行中取得的车队 ID
     * @return 包含单个车队详情的统一响应
     */
    @Override
    @GetMapping("/detail/{fleetId}")
    @Operation(summary = "获取车队详情",
            description = "查询当前企业下未删除的车队，电话和身份证号默认脱敏。")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功返回车队详情",
                    useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "车队 ID 不合法"),
            @ApiResponse(responseCode = "401", description = "未登录或登录凭证无效"),
            @ApiResponse(responseCode = "403", description = "登录信息缺少有效的企业 ID"),
            @ApiResponse(responseCode = "404", description = "未找到车队")
    })
    public JsonVO<FleetDetailVO> queryFleetDetail(
            @Parameter(description = "车队 ID", example = "2")
            @PathVariable("fleetId") Long fleetId) {

        UserDTO user = userContext.requireCurrentUser();

        if (fleetId == null || fleetId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "车队 ID 必须为正数");
        }

        FleetDetailVO detail =
                fleetQueryService.findDetail(fleetId, user.getEnterpriseId());

        if (detail == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "未找到车队");
        }

        return JsonVO.success(detail);
    }
}
