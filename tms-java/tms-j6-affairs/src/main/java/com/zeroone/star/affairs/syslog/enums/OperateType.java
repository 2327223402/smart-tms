package com.zeroone.star.affairs.syslog.enums;

/**
 * <p>
 * 描述：操作类型（编码与数据字典 dataTracerOperateType 的 value_code 一一对应）
 * </p>
 * <p>名称由数据字典维护，代码中不出现中文名称，新增操作类型只需在字典中追加字典项。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public enum OperateType {

    /**
     * 新增
     */
    ADD(1),

    /**
     * 修改
     */
    UPDATE(2),

    /**
     * 删除
     */
    DELETE(3),

    /**
     * 审核
     */
    AUDIT(4),

    /**
     * 分配负责人
     */
    ASSIGN(5),

    /**
     * 启用 / 停用
     */
    ENABLE(6),

    /**
     * 绑定关系（绑定车辆、添加车队司机等）
     */
    BIND(7),

    /**
     * 解绑关系（解绑车辆、移除车队司机等）
     */
    UNBIND(8);

    /**
     * 数据字典键编码
     */
    public static final String DICT_KEY = "dataTracerOperateType";

    /**
     * 操作类型编码
     */
    private final int code;

    OperateType(int code) {
        this.code = code;
    }

    /**
     * 获取操作类型编码
     *
     * @return 数据字典中对应的 value_code
     */
    public int getCode() {
        return code;
    }
}
