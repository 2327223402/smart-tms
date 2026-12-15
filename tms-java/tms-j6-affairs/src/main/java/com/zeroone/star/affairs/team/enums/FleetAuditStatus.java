package com.zeroone.star.affairs.team.enums;

/**
 * <p>
 * 车队审核状态枚举
 * </p>
 * <p>
 * 1.code：存入数据库或接口传输的状态值<br>
 * 2.description：便于展示的中文说明
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-team 原样迁入，仅调整包路径。
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
public enum FleetAuditStatus {

    PENDING(1, "待审核"),
    APPROVED(2, "审核通过"),
    REJECTED(3, "审核驳回");

    private final int code;
    private final String description;

    FleetAuditStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 按状态码查找枚举。
     *
     * @param code 状态码
     * @return 对应枚举，未知状态码返回 null
     */
    public static FleetAuditStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }

        for (FleetAuditStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }

        return null;
    }
}
