package com.zeroone.star.project.vo.login;

import com.zeroone.star.project.enums.login.LoginUserType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 当前登录用户信息。
 */
@Data
@Schema(description = "当前登录用户信息")
public class LoginVO {

    @Schema(description = "用户唯一编号", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "登录账号；司机端返回手机号", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "用户姓名", example = "张明")
    private String actualName;

    @Schema(description = "用户类型", example = "EMPLOYEE", requiredMode = Schema.RequiredMode.REQUIRED)
    private LoginUserType userType;

    @Schema(description = "所属企业ID", example = "1")
    private Long enterpriseId;

    @Schema(description = "所属企业名称", example = "零壹物流")
    private String enterpriseName;

    @Schema(description = "性别 0男 1女 2其他；司机端 0女 1男")
    private Integer gender;

    @Schema(description = "手机号码")
    private String phone;

    @Schema(description = "是否启用 1启用 0禁用", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Byte isEnabled;

    @Schema(description = "用户角色列表", example = "['ADMIN','MANAGER']")
    private List<String> roles;

    @Schema(description = "用户权限列表，用于前端按钮渲染与显隐")
    private List<PermissionVO> perms;
}
