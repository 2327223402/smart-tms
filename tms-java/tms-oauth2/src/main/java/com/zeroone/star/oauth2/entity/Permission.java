package com.zeroone.star.oauth2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <p>
 * 功能点权限投影，对应 t_menu 中 menu_type=3 的记录。
 * </p>
 * @author 阿伟
 */
@Getter
@Setter
@ToString
@TableName("t_menu")
public class Permission implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限编号
     */
    @TableId(value = "menu_id", type = IdType.INPUT)
    private Long id;

    /**
     * 权限编码
     */
    @TableField("perms_identifier")
    private String code;

    /**
     * 权限名称
     */
    @TableField("menu_name")
    private String name;

    /**
     * 归属菜单编号
     */
    @TableField("parent_id")
    private Long menuId;


}
