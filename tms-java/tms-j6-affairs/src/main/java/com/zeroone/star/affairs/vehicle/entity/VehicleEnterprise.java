package com.zeroone.star.affairs.vehicle.entity;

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
 * 车辆企业关联表 DO，对应数据表 t_vehicle_enterprise
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author Guuuy / 会走位的土豆雷 / 灵懈
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_vehicle_enterprise")
public class VehicleEnterprise implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID（主键）
     */
    @TableId(value = "vehicle_enterprise_id", type = IdType.INPUT)
    private Long vehicleEnterpriseId;

    /**
     * 车辆ID（关联 t_vehicle.vehicle_id）
     */
    private Long vehicleId;

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 经营方式
     */
    private Integer businessMode;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
