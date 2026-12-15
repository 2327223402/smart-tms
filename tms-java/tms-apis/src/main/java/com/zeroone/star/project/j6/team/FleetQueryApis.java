package com.zeroone.star.project.j6.team;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.query.j6.team.FleetPageQuery;
import com.zeroone.star.project.vo.JsonVO;
import com.zeroone.star.project.vo.j6.team.FleetListVO;
import com.zeroone.star.project.vo.j6.team.FleetDetailVO;
import jakarta.validation.Valid;

/**
 * 车队查询接口，定义车队查询的请求参数和返回结构。
 *
 * @author nono
 * @since 2026-11-16
 * @version 1.0.0
 */
public interface FleetQueryApis {

    /**
     * 根据筛选条件分页获取车队列表。
     *
     * @param query 车队筛选条件、页码和每页条数
     * @return 统一响应，包含当前页的车队记录和符合条件的总条数
     */
    JsonVO<PageDTO<FleetListVO>> queryFleetPage(@Valid FleetPageQuery query);
    /**
     * 根据车队 ID 获取单个车队的详情。
     *
     * @param fleetId 前端从车队列表中取得的车队 ID
     * @return 统一响应，成功时包含该车队的详情
     */
    JsonVO<FleetDetailVO> queryFleetDetail(Long fleetId);
}