package com.zeroone.star.oauth2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <p>
 * 权限资源
 * </p>
 * @author 阿伟
 */
@Getter
@Setter
@ToString
public class Permission implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限编号
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 权限编码
     */
    private String code;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 归属菜单编号
     */
    private Integer menuId;

    /**
     * 资源路径(为空表示仅前端展示的权限点)
     */
    private String url;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否启用 0 禁用 1 启用
     */
    private Integer isEnable;


}
