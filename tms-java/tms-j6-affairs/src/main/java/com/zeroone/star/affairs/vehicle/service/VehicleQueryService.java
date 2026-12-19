package com.zeroone.star.affairs.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleExcelDTO;
import com.zeroone.star.project.query.j6.vehicle.VehiclePageQuery;

/**
 * <p>
 * 描述：车辆查询服务接口
 * </p>
 * <p>
 * 迁移说明：由 vehicle 服务迁入 tms-j6-affairs，方法语义保持不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Guuuy
 * @version 1.0.0
 */
public interface VehicleQueryService extends IService<TVehicle> {

    /**
     * 根据ID查询车辆详情。
     *
     * @param id 车辆ID
     * @return 车辆详情，不存在时返回 null
     */
    VehicleDTO queryById(Long id);

    /**
     * 根据条件分页查询车辆。
     *
     * @param query 查询条件
     * @return 车辆分页数据
     */
    PageDTO<VehicleDTO> queryPage(VehiclePageQuery query);

    /**
     * 导出车辆信息，沿用列表筛选条件。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    PageDTO<VehicleExcelDTO> export(VehiclePageQuery query);
}
