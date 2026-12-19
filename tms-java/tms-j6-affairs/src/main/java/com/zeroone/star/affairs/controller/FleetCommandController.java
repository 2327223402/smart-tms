package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.team.service.FleetCommandService;
import com.zeroone.star.affairs.team.support.TeamUserContext;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.dto.j6.team.FleetAssignManagerDTO;
import com.zeroone.star.project.j6.team.FleetCommandApis;
import com.zeroone.star.project.vo.JsonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * <p>
 * 描述：车队操作控制器，对外提供批量分配负责人接口
 * </p>
 * <p>
 * 迁移说明：由 team 服务迁入，路径 /team/fleet/manager 与错误状态行为保持一致。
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
public class FleetCommandController implements FleetCommandApis {

    private final FleetCommandService fleetCommandService;
    private final TeamUserContext userContext;

    @Resource
    private OperateRecorder operateRecorder;

    public FleetCommandController(FleetCommandService fleetCommandService,
                                  TeamUserContext userContext) {
        this.fleetCommandService = fleetCommandService;
        this.userContext = userContext;
    }

    /**
     * 为选中的车队批量分配负责人。
     *
     * @param dto 车队 ID 列表和负责人 ID
     * @return 全部成功时返回 true
     */
    @Override
    @PutMapping("/manager")
    @Operation(summary = "分配负责人（支持批量）",
            description = "为当前企业下选中的车队批量分配负责人，全部成功或全部失败。")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "负责人分配成功",
                    useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400",
                    description = "参数不合法，或负责人、选中的车队不可用"),
            @ApiResponse(responseCode = "401",
                    description = "未登录或登录凭证无效"),
            @ApiResponse(responseCode = "403",
                    description = "登录信息缺少有效的企业 ID")
    })
    public JsonVO<Boolean> assignManager(
            @Valid @RequestBody FleetAssignManagerDTO dto) {

        // 企业和操作人信息来自登录用户。
        UserDTO user = userContext.requireCurrentUser();

        try {
            boolean success = fleetCommandService.assignManager(
                    dto,
                    user.getEnterpriseId(),
                    Long.parseLong(user.getId()),
                    user.getUsername());

            // 分配成功后按车队逐个留一条记录，业务调用失败时不写
            if (success) {
                operateRecorder.recordBatch(BillType.TEAM, OperateType.ASSIGN, dto.getFleetIds(),
                        "分配车队负责人：" + dto.getManagerId());
            }
            return JsonVO.success(success);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
