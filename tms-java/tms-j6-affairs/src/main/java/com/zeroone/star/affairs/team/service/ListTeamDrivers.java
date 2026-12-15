package com.zeroone.star.affairs.team.service;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.query.j6.team.TeamDriverPageQuery;
import com.zeroone.star.project.vo.j6.team.TeamDriverVO;

/**
 * <p>
 * 描述：获取车队司机列表（条件+分页）
 * </p>
 * @author 等待幸福
 * @version 1.0.0
 */
public interface ListTeamDrivers {

    /**
     * 分页查询车队司机列表
     * @param query 查询条件及分页参数
     * @return 车队司机分页数据
     */
    PageDTO<TeamDriverVO> listTeamDrivers(TeamDriverPageQuery query);
}
