package com.zeroone.star.affairs.syslog.enums;

/**
 * <p>
 * 描述：操作人类型（编码与数据字典 dataTracerOperatorType 的 value_code 一一对应）
 * </p>
 * <p>名称由数据字典维护，代码中不出现中文名称。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public enum OperatorType {

    /**
     * 员工
     */
    EMPLOYEE(1),

    /**
     * 司机
     */
    DRIVER(2),

    /**
     * 货主
     */
    SHIPPER(3),

    /**
     * 系统
     */
    SYSTEM(4);

    /**
     * 数据字典键编码
     */
    public static final String DICT_KEY = "dataTracerOperatorType";

    /**
     * 操作人类型编码
     */
    private final int code;

    OperatorType(int code) {
        this.code = code;
    }

    /**
     * 获取操作人类型编码
     *
     * @return 数据字典中对应的 value_code
     */
    public int getCode() {
        return code;
    }
}
