package com.zeroone.star.affairs.driver.service;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.driver.DriverDTO;
import com.zeroone.star.project.dto.j6.driver.DriverExcelDTO;
import com.zeroone.star.project.query.j6.driver.DriverPageQuery;

import java.util.List;

/**
 * <p>
 * 描述：司机查询业务接口（列表 / 详情 / 导出）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
public interface IDriverQueryService {

    /**
     * 分页查询当前企业的司机列表
     *
     * @param query 查询条件
     * @return 分页数据
     */
    PageDTO<DriverDTO> queryDriverPage(DriverPageQuery query);

    /**
     * 查询司机详情
     *
     * @param driverId 司机ID
     * @return 司机详情
     */
    DriverDTO queryDriverDetail(Long driverId);

    /**
     * 导出司机数据，沿用列表筛选条件且不分页
     *
     * @param query 查询条件
     * @return 导出数据
     */
    List<DriverExcelDTO> export(DriverPageQuery query);
}