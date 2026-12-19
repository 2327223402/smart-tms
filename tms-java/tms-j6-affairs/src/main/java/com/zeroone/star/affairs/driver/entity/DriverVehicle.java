package com.zeroone.star.affairs.driver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 司机车辆关联表 DO，对应数据表 t_driver_vehicle
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author Serendipity
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_driver_vehicle")
public class DriverVehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 司机车辆ID（主键）
     */
    @TableId(value = "driver_vehicle_id", type = IdType.INPUT)
    private Long driverVehicleId;

    /**
     * 司机ID（关联 t_driver.driver_id）
     */
    private Long driverId;

    /**
     * 车辆ID（关联 t_vehicle.vehicle_id）
     */
    private Long vehicleId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
