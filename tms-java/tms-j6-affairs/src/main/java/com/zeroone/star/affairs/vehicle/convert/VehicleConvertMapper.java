package com.zeroone.star.affairs.vehicle.convert;

import com.zeroone.star.affairs.vehicle.entity.TVehicle;
import com.zeroone.star.project.dto.j6.vehicle.VehicleDTO;
import com.zeroone.star.project.dto.j6.vehicle.VehicleExcelDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * <p>
 * 描述：车辆 DO 与接口返回对象之间的转换器
 * </p>
 * <p>
 * 迁移说明：原 vehicle 服务中的 msMapper，迁入后按职责放入 convert 包并规范化命名，
 * 映射规则（忽略未覆盖字段）保持不变。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Guuuy
 * @version 1.0.0
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VehicleConvertMapper {

    /**
     * 车辆 DO 转车辆详情。
     *
     * @param tVehicle 车辆 DO
     * @return 车辆详情
     */
    VehicleDTO vehicleToVehicleDTO(TVehicle tVehicle);

    /**
     * 车辆 DO 转导出对象。
     *
     * @param tVehicle 车辆 DO
     * @return 导出对象
     */
    VehicleExcelDTO vehicleToVehicleExcelDTO(TVehicle tVehicle);

}
