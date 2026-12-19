package com.zeroone.star.project.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理端账号登录请求。
 */
@Schema(description = "账号登录请求")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginDTO {

    @Schema(description = "企业ID，由获取企业信息接口返回", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    @Schema(description = "登录账号", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "登录账号不能为空")
    private String username;

    @Schema(description = "登录密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "登录密码不能为空")
    private String password;

    @Schema(description = "验证码唯一标识，由获取验证码接口返回", example = "a1b2c3d4e5f6")
    private String captchaUuid;

    @Schema(description = "用户输入的验证码", example = "8")
    private String captchaCode;
}
