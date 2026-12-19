package com.zeroone.star.affairs.syslog.enums;

/**
 * <p>
 * 描述：单据类型（编码与数据字典 dataTracerBillType 的 value_code 一一对应）
 * </p>
 * <p>名称由数据字典维护，代码中不出现中文名称，新增单据类型只需在字典中追加字典项。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public enum BillType {

    /**
     * 车辆
     */
    VEHICLE(1),

    /**
     * 挂车
     */
    TRAILER(2),

    /**
     * 司机
     */
    DRIVER(3),

    /**
     * 车队
     */
    TEAM(4);

    /**
     * 数据字典键编码
     */
    public static final String DICT_KEY = "dataTracerBillType";

    /**
     * 单据类型编码
     */
    private final int code;

    BillType(int code) {
        this.code = code;
    }

    /**
     * 获取单据类型编码
     *
     * @return 数据字典中对应的 value_code
     */
    public int getCode() {
        return code;
    }
}
