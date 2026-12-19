package com.zeroone.star.project.j6.team;

import com.zeroone.star.project.dto.j6.team.AddTeamDriverDTO;
import com.zeroone.star.project.dto.j6.team.RemoveTeamDriverDTO;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.query.j6.team.TeamDriverPageQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.team.TeamDriverVO;
import jakarta.validation.Valid;

/**
 * <p>
 * 描述：车队司机管理接口
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 等待幸福
 * @version 1.0.0
 */
public interface TeamDriverApis {

    /**
     * 分页查询车队司机列表（条件+分页）
     * @param query 查询条件及分页参数
     * @return 车队司机分页数据
     */
    JsonVO<PageDTO<TeamDriverVO>> queryDriverByPage(@Valid TeamDriverPageQuery query);

    /**
     * 添加车队司机
     * @param dto 添加参数（车队ID + 司机ID列表）
     * @return 处理结果
     */
    JsonVO<String> addDriver(@Valid AddTeamDriverDTO dto);

    /**
     * 移除车队司机
     * @param dto 移除参数（关联主键ID）
     * @return 处理结果
     */
    JsonVO<String> removeDriver(@Valid RemoveTeamDriverDTO dto);
}
