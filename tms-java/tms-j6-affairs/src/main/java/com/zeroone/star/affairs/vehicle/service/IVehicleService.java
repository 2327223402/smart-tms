package com.zeroone.star.affairs.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.dto.vehicle.VehicleAuditDTO;
import com.zeroone.star.project.dto.vehicle.VehicleBatchDTO;
import com.zeroone.star.project.dto.vehicle.VehicleManagerUpdateDTO;

/**
 * <p>
 * 描述：车辆批量操作服务类
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-vehicle 迁入。原实现基于 Vehicle/VehicleMapper，与
 * TVehicle/TVehicleMapper 同为 t_vehicle 表的映射；迁入后统一使用 TVehicle，
 * 避免同一张表出现两套实体。
 * </p>
 *
 * @author 灵檬
 * @version 1.0.0
 */
public interface IVehicleService extends IService<TVehicle> {

    /**
     * 批量审核车辆
     *
     * @param vehicleAuditDTO 批量审核数据
     * @return 是否成功
     */
    boolean batchAudit(VehicleAuditDTO vehicleAuditDTO);

    /**
     * 批量删除车辆
     *
     * @param vehicleBatchDTO 车辆ID集合
     * @return 是否成功
     */
    boolean batchDelete(VehicleBatchDTO vehicleBatchDTO);

    /**
     * 批量禁用车辆
     *
     * @param vehicleBatchDTO 车辆ID集合
     * @return 是否成功
     */
    boolean batchDisabled(VehicleBatchDTO vehicleBatchDTO);

    /**
     * 批量启用车辆
     *
     * @param vehicleBatchDTO 车辆ID集合
     * @return 是否成功
     */
    boolean batchEnabled(VehicleBatchDTO vehicleBatchDTO);

    /**
     * 批量修改车辆负责人
     *
     * @param vehicleManagerUpdateDTO 批量修改负责人数据
     * @return 是否成功
     */
    boolean updateManager(VehicleManagerUpdateDTO vehicleManagerUpdateDTO);
}
