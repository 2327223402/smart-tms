package com.zeroone.star.login.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <p>
 * 菜单（仅负责前端导航展示，不承担接口鉴权）
 * </p>
 * @author 阿伟
 */
@Getter
@Setter
public class Menu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单编号
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 菜单名
     */
    private String name;

    /**
     * 路由地址
     */
    private String path;

    /**
     * 前端组件路径
     */
    private String component;

    /**
     * 显示优先级别
     */
    private Integer priority;

    /**
     * 图标
     */
    private String icon;

    /**
     * 描述
     */
    private String description;

    /**
     * 父级菜单编号
     */
    private Integer parentMenuId;

    /**
     * 层次级别
     */
    private Integer level;

    /**
     * 类型 1目录 2菜单 3按钮(仅展示用)
     */
    private Integer menuType;

    /**
     * 是否启用 0 禁用 1 启用
     */
    private Integer isEnable;


}
