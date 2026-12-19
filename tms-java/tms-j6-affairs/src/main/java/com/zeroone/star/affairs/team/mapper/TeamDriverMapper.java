package com.zeroone.star.affairs.team.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.project.query.j6.team.TeamDriverPageQuery;
import com.zeroone.star.project.vo.j6.team.TeamDriverVO;
import com.zeroone.star.affairs.team.entity.FleetItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 车队司机 Mapper 接口
 * </p>
 * <p>说明：基于 t_fleet_item 关联表，通过 item_type=1 关联 t_driver 查询车队司机。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 等待幸福
 * @version 1.0.0
 */
public interface TeamDriverMapper extends BaseMapper<FleetItem> {

    /**
     * 分页查询车队司机列表（关联司机表）
     * @param page 分页参数
     * @param query 查询条件
     * @return 车队司机列表
     */
    List<TeamDriverVO> queryDriverByPage(Page<TeamDriverVO> page, @Param("query") TeamDriverPageQuery query);

    /**
     * 查询指定车队已关联的司机ID列表（item_type=1）
     * @param fleetId 车队ID
     * @return 已关联的司机ID列表
     */
    List<Long> selectDriverIdsByFleet(@Param("fleetId") Long fleetId);

    /**
     * 查询指定车队、指定司机的关联记录数量
     * @param fleetId 车队ID
     * @param driverId 司机ID
     * @return 关联记录数量
     */
    Long countByFleetAndDriver(@Param("fleetId") Long fleetId, @Param("driverId") Long driverId);

    /**
     * 统计给定司机ID列表中有效（未删除且审核通过）的司机数量
     * @param driverIds 司机ID列表
     * @return 有效司机数量
     */
    Long countValidDrivers(@Param("driverIds") List<Long> driverIds);
}
