package com.zeroone.star.affairs.team.service;

import com.zeroone.star.project.dto.j6.team.AddTeamDriverDTO;

/**
 * <p>
 * 描述：添加车队司机
 * </p>
 * @author 等待幸福
 * @version 1.0.0
 */
public interface AddDriverToTeam {

    /**
     * 向指定车队添加司机
     * @param dto 添加参数（车队ID + 司机ID列表）
     */
    void addDriverToTeam(AddTeamDriverDTO dto);
}
