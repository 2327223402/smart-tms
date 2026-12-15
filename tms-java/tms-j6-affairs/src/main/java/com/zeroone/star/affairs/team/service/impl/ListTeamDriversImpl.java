package com.zeroone.star.affairs.team.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.query.j6.team.TeamDriverPageQuery;
import com.zeroone.star.project.vo.j6.team.TeamDriverVO;
import com.zeroone.star.affairs.team.mapper.TeamDriverMapper;
import com.zeroone.star.affairs.team.service.ListTeamDrivers;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 描述：获取车队司机列表（条件+分页）实现
 * </p>
 * @author 等待幸福
 */
@Service
@AllArgsConstructor
@Slf4j
public class ListTeamDriversImpl implements ListTeamDrivers {

    private final TeamDriverMapper teamDriverMapper;

    /**
     * 分页查询车队司机列表
     * @param query 查询条件及分页参数
     * @return 车队司机分页数据
     */
    @Override
    public PageDTO<TeamDriverVO> listTeamDrivers(TeamDriverPageQuery query) {
        Page<TeamDriverVO> page = new Page<>(query.getPageIndex(), query.getPageSize());
        List<TeamDriverVO> records = teamDriverMapper.queryDriverByPage(page, query);
        page.setRecords(records);
        return PageDTO.create(page);
    }
}
