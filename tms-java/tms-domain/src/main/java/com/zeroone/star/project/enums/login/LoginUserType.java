package com.zeroone.star.project.enums.login;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 当前登录用户类型。
 */
@Schema(description = "登录用户类型")
public enum LoginUserType {
    EMPLOYEE,
    DRIVER
}
