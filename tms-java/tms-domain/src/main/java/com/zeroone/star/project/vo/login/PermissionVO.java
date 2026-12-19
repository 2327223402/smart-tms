package com.zeroone.star.project.vo.login;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 描述：权限资源显示数据对象，用于前端按钮显隐与按钮归属菜单的关联
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 阿伟学长
 * @version 1.0.0
 */
@Schema(description = "权限资源显示对象")
@Data
public class PermissionVO {
    @Schema(description = "权限编码，前端按钮显隐指令比对用", example = "sample:add", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "权限名称，即按钮文案，取自菜单表对应按钮行的名称", example = "添加", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(type = "string", description = "归属菜单编号，即按钮所在的页面菜单编号，用于和菜单树对上后把按钮挂到页面上", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long menuId;
}
