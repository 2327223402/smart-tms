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
 * 员工账号，对应 t_employee 表。
 * </p>
 * @author 阿伟
 */
@Getter
@Setter
@ToString
@TableName("t_employee")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户编号
     */
    @TableId(value = "employee_id", type = IdType.INPUT)
    private Long id;

    /**
     * 账户名
     */
    @TableField("login_name")
    private String username;

    /**
     * 密码
     */
    @TableField("login_pwd")
    private String password;

    /**
     * 员工姓名
     */
    @TableField("actual_name")
    private String actualName;

    /**
     * 性别 0男 1女 2其他
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 手机号码
     */
    @TableField("phone")
    private String phone;

    /**
     * 所属企业编号
     */
    @TableField("enterprise_id")
    private Long enterpriseId;

    /**
     * 是否被禁用 0否 1是
     */
    @TableField("disabled_flag")
    private Integer disabledFlag;

    /**
     * 是否删除 0否 1是
     */
    @TableField("deleted_flag")
    private Integer deletedFlag;

    /**
     * 离职状态 0否 1是
     */
    @TableField("leave_flag")
    private Integer leaveFlag;

    /**
     * 是否为企业管理员 0否 1是
     */
    @TableField("administrator_flag")
    private Integer administratorFlag;


}
