package com.zeroone.star.affairs.team.service.impl;

import com.zeroone.star.project.dto.j6.team.RemoveTeamDriverDTO;
import com.zeroone.star.affairs.team.entity.FleetItem;
import com.zeroone.star.affairs.team.mapper.TeamDriverMapper;
import com.zeroone.star.affairs.team.service.RemoveDriverFromTeam;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 描述：移除车队司机实现
 * </p>
 * @author 等待幸福
 */
@Service
@AllArgsConstructor
@Slf4j
public class RemoveDriverFromTeamImpl implements RemoveDriverFromTeam {

    /**
     * 关联类型：司机
     */
    private static final int ITEM_TYPE_DRIVER = 1;

    private final TeamDriverMapper teamDriverMapper;

    /**
     * 从指定车队移除司机
     * @param dto 移除参数（关联主键ID）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeDriverFromTeam(RemoveTeamDriverDTO dto) {
        Long fleetItemId = dto.getFleetItemId();

        // 1. 校验关联记录是否存在
        FleetItem item = teamDriverMapper.selectById(fleetItemId);
        if (item == null) {
            throw new RuntimeException("车队司机关联记录不存在");
        }

        // 2. 校验关联类型是否为司机
        if (item.getItemType() == null || item.getItemType() != ITEM_TYPE_DRIVER) {
            throw new RuntimeException("关联记录类型不是司机，无法移除");
        }

        // 3. 删除关联记录
        teamDriverMapper.deleteById(fleetItemId);
        log.info("移除车队司机成功，fleetItemId={}, fleetId={}, driverId={}",
                fleetItemId, item.getFleetId(), item.getItemId());
    }
}
