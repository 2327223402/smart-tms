package com.zeroone.star.affairs.driver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 司机余额变动记录 DO，对应数据表 t_driver_balance_record
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 小锐姨
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_driver_balance_record")
public class DriverBalanceRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "driver_balance_record_id", type = IdType.INPUT)
    private Long driverBalanceRecordId;

    /**
     * 余额Id（关联 t_driver_balance.driver_balance_id）
     */
    private Long balanceId;

    /**
     * 司机Id（关联 t_driver.driver_id）
     */
    private Long driverId;

    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 交易类型
     */
    private Integer tradeType;

    /**
     * 交易类型描述
     */
    private String tradeTypeDesc;

    /**
     * 交易内容
     */
    private String tradeContent;

    /**
     * 关联单据id
     */
    private Long relateOrderId;

    /**
     * 收入标识
     */
    private Integer incomeFlag;

    /**
     * 变动前金额
     */
    private BigDecimal beforeBalance;

    /**
     * 变动金额
     */
    private BigDecimal changeBalance;

    /**
     * 变动后金额
     */
    private BigDecimal afterBalance;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
