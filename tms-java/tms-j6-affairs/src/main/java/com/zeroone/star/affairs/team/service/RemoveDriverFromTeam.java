package com.zeroone.star.affairs.team.service;

import com.zeroone.star.project.dto.j6.team.RemoveTeamDriverDTO;

/**
 * <p>
 * 描述：移除车队司机
 * </p>
 * @author 等待幸福
 * @version 1.0.0
 */
public interface RemoveDriverFromTeam {

    /**
     * 从指定车队移除司机
     * @param dto 移除参数（关联主键ID）
     */
    void removeDriverFromTeam(RemoveTeamDriverDTO dto);
}
