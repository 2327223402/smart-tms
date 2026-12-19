package com.zeroone.star.affairs.team.service;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamVehicleDTO;
import com.zeroone.star.project.query.j6.team.bind.vehicle.TeamVehicleQuery;
import com.zeroone.star.project.vo.j6.team.bind.vehicle.TeamVehicleVO;

/**
 * <p>
 * 描述：车队车辆关系业务接口
 * </p>
 * <p>
 * 负责车队车辆列表查询、批量添加车辆关系和批量移除车辆关系。
 * Controller 负责接口参数接收，具体校验和数据库操作由该服务完成。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
public interface TeamVehicleBindService {

    /**
     * 分页查询指定车队下的车辆。
     *
     * @param query 车队和车辆筛选条件
     * @return 车队车辆分页结果
     */
    PageDTO<TeamVehicleVO> queryTeamVehicleList(TeamVehicleQuery query);

    /**
     * 批量添加车辆到指定车队。
     * <p>
     * 添加前会校验车队、车辆所属企业，并跳过已经绑定的车辆。
     * </p>
     *
     * @param dto 车队编号和车辆编号集合
     * @return 实际新增的关系数量
     */
    int addTeamVehicles(TeamVehicleDTO dto);

    /**
     * 批量移除指定车队中的车辆。
     * <p>
     * 只删除车辆关系，不删除车辆主数据。
     * </p>
     *
     * @param dto 车队编号和车辆编号集合
     * @return 实际删除的关系数量
     */
    int removeTeamVehicles(TeamVehicleDTO dto);
}
