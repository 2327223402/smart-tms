package com.zeroone.star.project.j6.driver;

import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.driver.DriverDTO;
import com.zeroone.star.project.query.j6.driver.DriverPageQuery;
import com.zeroone.star.project.vo.JsonVO;
import jakarta.servlet.http.HttpServletResponse;

/**
 * <p>
 * 描述：司机查询、详情、导出接口定义
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public interface DriverQueryApis {

    /**
     * 分页查询司机列表
     *
     * @param query 司机分页查询条件
     * @return 分页数据
     */
    JsonVO<PageDTO<DriverDTO>> queryDriverPage(DriverPageQuery query);

    /**
     * 查询司机详情
     *
     * @param driverId 司机ID
     * @return 司机详情
     */
    JsonVO<DriverDTO> queryDriverDetail(Long driverId);

    /**
     * 导出司机
     *
     * @param query    沿用列表筛选条件（不分页）
     * @param response 输出流
     */
    void export(DriverPageQuery query, HttpServletResponse response);
}
