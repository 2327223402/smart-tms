package com.zeroone.star.affairs.team.entity;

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
 * 车队-司机车辆关联表 DO，对应数据表 t_fleet_item
 * </p>
 * <p>说明：通过 item_type 区分关联类型，1 表示司机，2 表示车辆；item_id 关联对应主表主键。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 😎😂 / 等待幸福
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_fleet_item")
public class FleetItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 唯一ID（主键）
     */
    @TableId(value = "fleet_item_id", type = IdType.INPUT)
    private Long fleetItemId;

    /**
     * 车队ID（关联 t_fleet.fleet_id）
     */
    private Long fleetId;

    /**
     * 关联ID（item_type=1 时为司机ID，item_type=2 时为车辆ID）
     */
    private Long itemId;

    /**
     * 关联类型 1司机 2车辆
     */
    private Integer itemType;

    /**
     * 创建人ID
     */
    private Long createUserId;

    /**
     * 创建人名称
     */
    private String createUserName;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
