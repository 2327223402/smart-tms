package com.zeroone.star.affairs.controller;

import com.zeroone.star.affairs.syslog.enums.BillType;
import com.zeroone.star.affairs.syslog.enums.OperateType;
import com.zeroone.star.affairs.syslog.support.OperateRecorder;
import com.zeroone.star.affairs.team.service.AddDriverToTeam;
import com.zeroone.star.affairs.team.service.ListTeamDrivers;
import com.zeroone.star.affairs.team.service.RemoveDriverFromTeam;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.team.AddTeamDriverDTO;
import com.zeroone.star.project.dto.j6.team.RemoveTeamDriverDTO;
import com.zeroone.star.project.j6.team.TeamDriverApis;
import com.zeroone.star.project.query.j6.team.TeamDriverPageQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.team.TeamDriverVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 描述：车队与司机绑定接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 等待的幸福
 * @version 1.0.0
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/team")
@Tag(name = "车队管理", description = "车队管理接口")
public class TeamDriverBindController implements TeamDriverApis {

    @Resource
    private ListTeamDrivers listTeamDrivers;
    @Resource
    private AddDriverToTeam addDriverToTeam;
    @Resource
    private RemoveDriverFromTeam removeDriverFromTeam;
    @Resource
    private OperateRecorder operateRecorder;

    @Operation(summary = "获取车队司机列表（条件+分页）")
    @GetMapping("/fleet/driver/page")
    @Override
    public JsonVO<PageDTO<TeamDriverVO>> queryDriverByPage(@Valid TeamDriverPageQuery query) {
        try {
            PageDTO<TeamDriverVO> page = listTeamDrivers.listTeamDrivers(query);
            return JsonVO.success(page);
        } catch (Exception e) {
            log.error("查询车队司机列表失败", e);
            return JsonVO.fail(e.getMessage());
        }
    }

    @Operation(summary = "添加车队司机")
    @PostMapping("/fleet/driver/add")
    @Override
    public JsonVO<String> addDriver(@RequestBody @Valid AddTeamDriverDTO dto) {
        try {
            addDriverToTeam.addDriverToTeam(dto);
            operateRecorder.record(BillType.TEAM, OperateType.BIND, dto.getFleetId(), "添加车队司机");
            return JsonVO.success("添加车队司机成功");
        } catch (Exception e) {
            log.error("添加车队司机失败", e);
            return JsonVO.fail(e.getMessage());
        }
    }

    @Operation(summary = "移除车队司机")
    @DeleteMapping("/fleet/driver/remove")
    @Override
    public JsonVO<String> removeDriver(@RequestBody @Valid RemoveTeamDriverDTO dto) {
        try {
            removeDriverFromTeam.removeDriverFromTeam(dto);
            // 入参仅有车队司机关联ID（fleetItemId），拿不到车队ID，暂不记录操作记录
            return JsonVO.success("移除车队司机成功");
        } catch (Exception e) {
            log.error("移除车队司机失败", e);
            return JsonVO.fail(e.getMessage());
        }
    }
}
