package com.zeroone.star.affairs.team.exception;

/**
 * <p>
 * 车队业务异常
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-team 原样迁入，仅调整包路径。
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
public class FleetBizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FleetBizException(String message) {
        super(message);
    }

    public FleetBizException(String message, Throwable cause) {
        super(message, cause);
    }
}
