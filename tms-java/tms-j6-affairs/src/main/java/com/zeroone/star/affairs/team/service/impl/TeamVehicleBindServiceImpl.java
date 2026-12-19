package com.zeroone.star.affairs.team.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.affairs.team.TeamItemType;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.entity.FleetItem;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.affairs.team.mapper.TeamVehicleBindMapper;
import com.zeroone.star.affairs.team.service.TeamVehicleBindService;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamVehicleDTO;
import com.zeroone.star.project.query.j6.team.bind.vehicle.TeamVehicleQuery;
import com.zeroone.star.project.vo.j6.team.bind.vehicle.TeamVehicleVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 描述：车队车辆关系业务实现
 * </p>
 * <p>
 * 负责车队车辆查询、车辆企业校验、重复关系过滤以及关系的新增和移除。
 * </p>
 * <p>
 * 迁移说明：由 team 服务迁入 tms-j6-affairs。原实现使用的 TeamMapper
 * 与 affairs 已有的 FleetMapper（同为 {@code t_fleet} 的 BaseMapper）重复，
 * 这里统一改用 FleetMapper，数据访问行为不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Service
public class TeamVehicleBindServiceImpl implements TeamVehicleBindService {

    @Resource
    private FleetMapper fleetMapper;

    @Resource
    private TeamVehicleBindMapper teamVehicleBindMapper;

    @Resource
    private UserHolder userHolder;

    /**
     * 分页查询指定车队下的车辆。
     *
     * @param query 车队和车辆筛选条件
     * @return 车队车辆分页结果
     */
    @Override
    public PageDTO<TeamVehicleVO> queryTeamVehicleList(TeamVehicleQuery query) {
        // 查询前先确认车队存在，避免使用无效车队编号进行联表查询。
        requireTeam(query.getTeamId());
        Page<TeamVehicleVO> page = new Page<>(query.getPageIndex(), query.getPageSize());
        return PageDTO.create(teamVehicleBindMapper.selectTeamVehiclePage(page, query));
    }

    /**
     * 批量添加车辆到指定车队。
     * <p>
     * 处理流程：校验车队、去重车辆编号、校验车辆企业、
     * 过滤已绑定车辆、记录创建人和批量写入关系。
     * </p>
     *
     * @param dto 车队编号和车辆编号集合
     * @return 实际新增的关系数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addTeamVehicles(TeamVehicleDTO dto) {
        // 车队所属企业是车辆校验的企业范围。
        Fleet team = requireTeam(dto.getTeamId());
        // 同一请求中重复出现的车辆编号只处理一次。
        List<Long> vehicleIds = distinctIds(dto.getVehicleIds());
        // 查询车辆时同时校验车辆未删除且与车队属于同一企业。
        List<TVehicle> vehicles = teamVehicleBindMapper.selectVehiclesByIds(
                vehicleIds, team.getEnterpriseId());
        if (vehicles.size() != vehicleIds.size()) {
            throw new IllegalArgumentException("部分车辆不存在或不属于当前车队企业");
        }

        // 查询已经存在的车辆关系，重复绑定的车辆直接跳过。
        Set<Long> boundIds = teamVehicleBindMapper.selectList(
                        Wrappers.<FleetItem>lambdaQuery()
                                .eq(FleetItem::getFleetId, dto.getTeamId())
                                .eq(FleetItem::getItemType, TeamItemType.VEHICLE.getValue())
                                .in(FleetItem::getItemId, vehicleIds))
                .stream()
                .map(FleetItem::getItemId)
                .collect(Collectors.toSet());

        // 车队关系表需要记录创建人，因此必须存在有效登录用户。
        UserDTO currentUser = requireCurrentUser();
        int added = 0;
        for (Long vehicleId : vehicleIds) {
            if (boundIds.contains(vehicleId)) {
                continue;
            }
            // item_type 固定为 2，确保只写入车辆关系，不误写司机关系。
            FleetItem item = new FleetItem();
            item.setFleetItemId(IdWorker.getId());
            item.setFleetId(dto.getTeamId());
            item.setItemId(vehicleId);
            item.setItemType(TeamItemType.VEHICLE.getValue());
            item.setCreateUserId(parseUserId(currentUser));
            item.setCreateUserName(currentUser.getUsername());
            added += teamVehicleBindMapper.insert(item);
        }
        return added;
    }

    /**
     * 批量移除车队中的车辆关系。
     *
     * @param dto 车队编号和车辆编号集合
     * @return 实际删除的关系数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeTeamVehicles(TeamVehicleDTO dto) {
        requireTeam(dto.getTeamId());
        List<Long> vehicleIds = distinctIds(dto.getVehicleIds());
        // 只删除车辆类型的关系，不影响同车队的司机关系。
        return teamVehicleBindMapper.delete(
                Wrappers.<FleetItem>lambdaQuery()
                        .eq(FleetItem::getFleetId, dto.getTeamId())
                        .eq(FleetItem::getItemType, TeamItemType.VEHICLE.getValue())
                        .in(FleetItem::getItemId, vehicleIds));
    }

    /**
     * 查询车队并校验车队是否存在。
     *
     * @param teamId 车队编号
     * @return 车队数据
     * @throws IllegalArgumentException 车队不存在时抛出
     */
    private Fleet requireTeam(Long teamId) {
        Fleet team = fleetMapper.selectById(teamId);
        if (team == null) {
            throw new IllegalArgumentException("车队不存在");
        }
        return team;
    }

    /**
     * 对车辆编号进行去重，同时保持原有顺序。
     *
     * @param ids 原始车辆编号集合
     * @return 去重后的不可变集合
     */
    private List<Long> distinctIds(List<Long> ids) {
        return List.copyOf(new LinkedHashSet<>(ids));
    }

    /**
     * 获取当前请求的登录用户。
     *
     * @return 当前登录用户
     * @throws IllegalStateException 无法获取登录用户时抛出
     */
    private UserDTO requireCurrentUser() {
        UserDTO user = userHolder.getCurrentUser();
        if (user == null || !StringUtils.hasText(user.getId())) {
            throw new IllegalStateException("未获取到当前登录用户");
        }
        return user;
    }

    /**
     * 将用户上下文中的字符串编号转换为数据库使用的大整数编号。
     *
     * @param user 当前登录用户
     * @return 数据库用户编号
     */
    private Long parseUserId(UserDTO user) {
        try {
            return Long.valueOf(user.getId());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("当前用户编号格式不正确", exception);
        }
    }
}
