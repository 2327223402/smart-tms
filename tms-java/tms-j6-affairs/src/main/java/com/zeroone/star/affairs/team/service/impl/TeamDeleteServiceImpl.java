package com.zeroone.star.affairs.team.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.entity.FleetBank;
import com.zeroone.star.affairs.team.entity.FleetItem;
import com.zeroone.star.affairs.team.mapper.FleetBankMapper;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.affairs.team.mapper.TeamVehicleBindMapper;
import com.zeroone.star.affairs.team.service.TeamDeleteService;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamDeleteDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * <p>
 * 描述：车队独立删除业务实现
 * </p>
 * <p>
 * 删除车队前校验登录状态和车队存在性，在同一个事务中先清理
 * 车队的车辆、司机关联关系，再删除车队主数据。
 * </p>
 * <p>
 * 迁移说明：由 team 服务迁入 tms-j6-affairs。原实现中的 TeamMapper
 * 与 affairs 已有的 FleetMapper 重复，这里统一改用 FleetMapper。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Service
public class TeamDeleteServiceImpl implements TeamDeleteService {

    @Resource
    private FleetMapper fleetMapper;

    @Resource
    private TeamVehicleBindMapper teamVehicleBindMapper;

    @Resource
    private FleetBankMapper fleetBankMapper;

    @Resource
    private UserHolder userHolder;

    /**
     * 批量删除车队。
     *
     * @param dto 待删除车队编号集合
     * @return 实际删除的车队数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeTeams(TeamDeleteDTO dto) {
        // 删除属于高风险操作，必须处于有效登录状态。
        UserDTO user = userHolder.getCurrentUser();
        if (user == null || !StringUtils.hasText(user.getId())) {
            throw new IllegalStateException("未获取到当前登录用户");
        }

        // 对车队编号去重，避免重复编号影响存在性校验。
        List<Long> teamIds = List.copyOf(new LinkedHashSet<>(dto.getTeamIds()));
        // 所有车队必须真实存在，部分不存在时不执行任何删除。
        List<Fleet> teams = fleetMapper.selectBatchIds(teamIds);
        if (teams.size() != teamIds.size()) {
            throw new IllegalArgumentException("部分车队不存在");
        }

        // t_fleet_item 同时保存车辆和司机关系，因此按车队整体删除。
        teamVehicleBindMapper.delete(
                Wrappers.<FleetItem>lambdaQuery()
                        .in(FleetItem::getFleetId, teamIds));
        // 车队银行账号属于车队从属数据，需要和车队关系在同一事务内清理。
        fleetBankMapper.delete(
                Wrappers.<FleetBank>lambdaQuery()
                        .in(FleetBank::getFleetId, teamIds));
        // 关联关系删除完成后，再删除车队主数据。
        return fleetMapper.deleteBatchIds(teamIds);
    }
}
