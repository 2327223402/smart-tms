package com.zeroone.star.affairs.team.service;

import com.zeroone.star.project.dto.j6.team.bind.vehicle.TeamDeleteDTO;

/**
 * <p>
 * 描述：车队独立删除业务接口
 * </p>
 * <p>
 * 与车队新增、修改、审核服务分离，专门处理批量删除车队和关联关系。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
public interface TeamDeleteService {

    /**
     * 批量删除车队。
     * <p>
     * 先删除车队下的车辆和司机关联关系，再删除车队主数据。
     * </p>
     *
     * @param dto 待删除车队编号集合
     * @return 实际删除的车队数量
     */
    int removeTeams(TeamDeleteDTO dto);
}
