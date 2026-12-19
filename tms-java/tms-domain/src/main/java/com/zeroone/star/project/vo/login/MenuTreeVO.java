package com.zeroone.star.project.vo.login;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import com.zeroone.star.project.utils.tree.TreeNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 树状菜单显示数据。
 */
@Data
@Schema(description = "树状菜单显示数据")
public class MenuTreeVO extends TreeNode {

    @Schema(type = "string", description = "菜单ID", example = "1")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Schema(description = "菜单名称", example = "主页")
    private String text;

    @Schema(description = "图标", example = "dashboard")
    private String icon;

    @Schema(description = "路由地址", example = "/dashboard")
    private String href;

    @Schema(description = "前端组件路径", example = "pit/sample/index")
    private String component;

    @Schema(description = "菜单类型 1目录 2菜单 3功能点", example = "2")
    private Integer menuType;

    @Schema(type = "string", description = "父级菜单编号", example = "0")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pid;

    @Schema(description = "权限字符串")
    private String perms;

    @Schema(description = "权限标识")
    private String permsIdentifier;

    @Schema(description = "是否为平台端菜单 0否 1是")
    private Integer platformFlag;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "显示状态 1显示 0隐藏")
    private Integer visibleFlag;

    @Schema(description = "节点包含的子节点")
    public List<MenuTreeVO> getChildren() {
        return childrenElementTrans();
    }
}
