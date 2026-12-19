package com.zeroone.star.login.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 菜单实体，对应 t_menu 表
 * </p>
 * @author 阿伟
 */
@Getter
@Setter
@ToString
@TableName("t_menu")
public class Menu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单编号
     */
    @TableId(value = "menu_id", type = IdType.INPUT)
    private Long menuId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型 1目录 2菜单 3按钮
     */
    private Integer menuType;

    /**
     * 平台标记
     */
    private Integer platformFlag;

    /**
     * 父级菜单编号
     */
    private Long parentId;

    /**
     * 排序号
     */
    private Integer sort;

    /**
     * 路由地址
     */
    private String path;

    /**
     * 前端组件路径
     */
    private String component;

    /**
     * 权限标识
     */
    private String perms;

    /**
     * 权限编码
     */
    private String permsIdentifier;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 右键菜单编号
     */
    private Long contextMenuId;

    /**
     * 是否外链
     */
    private Integer frameFlag;

    /**
     * 是否缓存
     */
    private Integer cacheFlag;

    /**
     * 是否可见
     */
    private Integer visibleFlag;

    /**
     * 是否禁用
     */
    private Integer disabledFlag;

    /**
     * 是否删除
     */
    private Integer deletedFlag;

    private Long createUserId;

    private LocalDateTime createTime;

    private Long updateUserId;

    private LocalDateTime updateTime;
}