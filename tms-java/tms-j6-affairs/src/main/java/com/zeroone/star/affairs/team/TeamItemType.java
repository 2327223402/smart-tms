package com.zeroone.star.affairs.team;

/**
 * <p>
 * 描述：车队关联对象类型
 * </p>
 * <p>
 * 对应数据库表 {@code t_fleet_item} 的 {@code item_type} 字段，
 * 用于区分车队关联的是司机还是车辆。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
public enum TeamItemType {
    /**
     * 车队关联司机。
     */
    DRIVER(1),

    /**
     * 车队关联车辆。
     */
    VEHICLE(2);

    /**
     * 数据库 {@code item_type} 字段对应的值。
     */
    private final int value;

    /**
     * 创建车队关联类型。
     *
     * @param value 数据库类型值
     */
    TeamItemType(int value) {
        this.value = value;
    }

    /**
     * 获取数据库类型值。
     *
     * @return 数据库 {@code item_type} 字段值
     */
    public int getValue() {
        return value;
    }
}
