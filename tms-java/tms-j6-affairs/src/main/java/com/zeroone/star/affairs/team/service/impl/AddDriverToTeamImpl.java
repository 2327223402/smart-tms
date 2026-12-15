package com.zeroone.star.affairs.team.service.impl;

import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.team.AddTeamDriverDTO;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.entity.FleetItem;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.affairs.team.mapper.TeamDriverMapper;
import com.zeroone.star.affairs.team.service.AddDriverToTeam;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 描述：添加车队司机实现
 * </p>
 * @author 等待幸福
 */
@Service
@AllArgsConstructor
@Slf4j
public class AddDriverToTeamImpl implements AddDriverToTeam {

    /**
     * 关联类型：司机
     */
    private static final int ITEM_TYPE_DRIVER = 1;

    private final TeamDriverMapper teamDriverMapper;
    private final FleetMapper fleetMapper;
    private final UserHolder userHolder;

    /**
     * 向指定车队添加司机
     * @param dto 添加参数（车队ID + 司机ID列表）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDriverToTeam(AddTeamDriverDTO dto) {
        Long fleetId = dto.getFleetId();
        List<Long> driverIdList = dto.getDriverIdList();

        // 1. 校验车队是否存在且未删除
        Fleet fleet = fleetMapper.selectById(fleetId);
        if (fleet == null || Boolean.TRUE.equals(fleet.getDeletedFlag())) {
            throw new RuntimeException("车队不存在或已被删除");
        }

        // 2. 校验司机是否有效（存在、未删除、审核通过）
        long validCount = teamDriverMapper.countValidDrivers(driverIdList);
        if (validCount != driverIdList.size()) {
            throw new RuntimeException("存在无效司机，请刷新后重试");
        }

        // 3. 过滤已关联的司机，避免重复添加
        List<Long> existDriverIds = teamDriverMapper.selectDriverIdsByFleet(fleetId);
        List<Long> toAddDriverIds = driverIdList.stream()
                .filter(id -> !existDriverIds.contains(id))
                .collect(Collectors.toList());
        if (toAddDriverIds.isEmpty()) {
            log.warn("司机均已关联该车队，无需重复添加，fleetId={}", fleetId);
            return;
        }

        // 4. 获取当前操作用户信息
        UserDTO currentUser = userHolder.getCurrentUser();
        Long createUserId = currentUser != null && currentUser.getId() != null
                ? Long.valueOf(currentUser.getId()) : null;
        String createUserName = currentUser != null ? currentUser.getUsername() : null;

        // 5. 批量写入关联记录
        LocalDateTime now = LocalDateTime.now();
        List<FleetItem> addList = toAddDriverIds.stream().map(driverId -> {
            FleetItem item = new FleetItem();
            item.setFleetId(fleetId);
            item.setItemId(driverId);
            item.setItemType(ITEM_TYPE_DRIVER);
            item.setCreateUserId(createUserId);
            item.setCreateUserName(createUserName);
            item.setCreateTime(now);
            item.setUpdateTime(now);
            return item;
        }).collect(Collectors.toList());

        for (FleetItem item : addList) {
            teamDriverMapper.insert(item);
        }
        log.info("添加车队司机成功，fleetId={}, driverIds={}", fleetId, toAddDriverIds);
    }
}
