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
 * 角色表，对应 t_role。
 * </p>
 * @author 阿伟
 */
@Getter
@Setter
@ToString
@TableName("t_role")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 唯一ID
     */
    @TableId(value = "role_id", type = IdType.INPUT)
    private Long id;

    /**
     * 角色名
     */
    @TableField("role_name")
    private String name;

    /**
     * 关键词
     */
    @TableField("role_code")
    private String keyword;

    /**
     * 角色描述
     */
    @TableField("remark")
    private String description;

    /**
     * 所属企业编号
     */
    @TableField("enterprise_id")
    private Long enterpriseId;


}
