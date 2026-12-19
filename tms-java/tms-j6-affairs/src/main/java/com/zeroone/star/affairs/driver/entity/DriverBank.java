package com.zeroone.star.affairs.driver.entity;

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
 * 司机银行信息 DO，对应数据表 t_driver_bank
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 糠糠
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_driver_bank")
public class DriverBank implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "bank_id", type = IdType.INPUT)
    private Long bankId;

    /**
     * 司机ID（关联 t_driver.driver_id）
     */
    private Long driverId;

    /**
     * 银行类型
     */
    private String bankType;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 支行名称
     */
    private String bankBranchName;

    /**
     * 开户名
     */
    private String accountName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 附件
     */
    private String bankCardFrontAttachment;

    /**
     * 默认状态
     */
    private Boolean defaultFlag;

    /**
     * 是否为纳税人信息
     */
    private Boolean taxpayerFlag;

    /**
     * 删除状态
     */
    private Boolean deletedFlag;

    /**
     * 创建人ID
     */
    private Long createUserId;

    /**
     * 创建人名称
     */
    private String createUserName;

    /**
     * 创建人类型
     */
    private Integer createUserType;

    /**
     * 创建人类型描述
     */
    private String createUserTypeDesc;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
