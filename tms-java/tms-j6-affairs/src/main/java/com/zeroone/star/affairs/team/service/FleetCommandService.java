package com.zeroone.star.affairs.team.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.project.dto.j6.team.FleetAssignManagerDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 描述：车队操作服务，负责批量分配负责人
 * </p>
 * <p>
 * 迁移说明：由 team 服务原样迁入 tms-j6-affairs，参数校验、企业范围校验、
 * 行锁校验和更新时间写入的行为保持不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author nono
 * @version 1.0.0
 */
@Service
public class FleetCommandService {

    private final FleetMapper fleetMapper;

    public FleetCommandService(FleetMapper fleetMapper) {
        this.fleetMapper = fleetMapper;
    }

    /**
     * 将选中的车队统一分配给指定负责人。
     *
     * @param dto          车队列表和负责人
     * @param enterpriseId 当前操作人所属企业
     * @param operatorId   当前操作人 ID
     * @param operatorName 当前操作人名称
     * @return 全部操作成功时返回 true，失败时抛出异常
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean assignManager(FleetAssignManagerDTO dto,
                                 long enterpriseId,
                                 long operatorId,
                                 String operatorName) {
        // 即使绕过 Controller 直接调用，也要检查参数。
        if (dto == null || dto.getManagerId() == null
                || dto.getManagerId() <= 0) {
            throw new IllegalArgumentException("请选择有效的负责人");
        }
        if (dto.getFleetIds() == null || dto.getFleetIds().isEmpty()) {
            throw new IllegalArgumentException("请至少选择一支车队");
        }
        if (dto.getFleetIds().stream()
                .anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("车队 ID 必须为正数");
        }
        if (enterpriseId <= 0 || operatorId <= 0
                || !StringUtils.hasText(operatorName)) {
            throw new IllegalArgumentException("企业和操作人信息不完整");
        }

        // 去重，避免重复 ID 影响数量检查。
        List<Long> fleetIds = dto.getFleetIds().stream()
                .distinct()
                .sorted()
                .toList();
        long managerId = dto.getManagerId();

        // 负责人必须属于当前企业，且未删除、未禁用、未离职。
        if (fleetMapper.lockAvailableManager(managerId, enterpriseId) == null) {
            throw new IllegalArgumentException("负责人不存在或不可用");
        }

        // 全部车队检查通过后才开始更新。
        List<Long> availableIds =
                fleetMapper.lockAvailableFleetIds(fleetIds, enterpriseId);
        if (availableIds.size() != fleetIds.size()) {
            throw new IllegalArgumentException(
                    "部分车队不存在、已删除或不属于当前企业");
        }

        // 一次更新选中的车队，同时记录操作人和操作时间。
        fleetMapper.update(null, Wrappers.<Fleet>lambdaUpdate()
                .set(Fleet::getManagerId, managerId)
                .set(Fleet::getUpdateUserId, operatorId)
                .set(Fleet::getUpdateUserName, operatorName)
                .set(Fleet::getUpdateTime, LocalDateTime.now())
                .eq(Fleet::getEnterpriseId, enterpriseId)
                .eq(Fleet::getDeletedFlag, false)
                .in(Fleet::getFleetId, fleetIds));

        return true;
    }
}
