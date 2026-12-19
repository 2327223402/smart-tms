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
 * 司机税务登记 DO，对应数据表 t_driver_tax_register
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 糠糠
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_driver_tax_register")
public class DriverTaxRegister implements Serializable {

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
     * 姓名
     */
    private String name;

    /**
     * 纳税人身份证号
     */
    private String idCard;

    /**
     * 纳税人手机号
     */
    private String phone;

    /**
     * 纳税人地址
     */
    private String address;

    /**
     * 纳税人身份证正面
     */
    private String idCardFrontAttachment;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
