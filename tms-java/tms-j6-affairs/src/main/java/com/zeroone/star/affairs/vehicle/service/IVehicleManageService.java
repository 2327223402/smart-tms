package com.zeroone.star.affairs.vehicle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.dto.j6.vehicle.VehicleAddDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleModifyDTO;
import com.zeroone.star.project.query.j6.vehicle.VehicleBusinessModeQuery;
import com.zeroone.star.project.vo.j6.VehicleVO;

/**
 * <p>
 * 描述：车辆新增、修改与经营方式维护服务
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-vehicle 原样迁入，方法签名保持不变。
 * </p>
 *
 * @author 灵檬
 * @version 1.0.0
 */
public interface IVehicleManageService extends IService<TVehicle> {

    /**
     * 新增车辆。
     *
     * @param addDTO 新增参数
     * @return 车辆信息
     */
    VehicleVO addVehicle(VehicleAddDTO addDTO);

    /**
     * 修改车辆。
     *
     * @param modifyDTO 修改参数
     * @return 车辆信息
     */
    VehicleVO modifyVehicle(VehicleModifyDTO modifyDTO);

    /**
     * 修改经营方式。
     *
     * @param query 经营方式参数
     * @return 车辆信息
     */
    VehicleVO modifyBusinessMode(VehicleBusinessModeQuery query);
}
