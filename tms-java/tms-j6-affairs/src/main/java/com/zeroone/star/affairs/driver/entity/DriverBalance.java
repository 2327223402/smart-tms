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
 * 司机余额 DO，对应数据表 t_driver_balance
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 小锐姨
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_driver_balance")
public class DriverBalance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "driver_balance_id", type = IdType.INPUT)
    private Long driverBalanceId;

    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 司机ID（关联 t_driver.driver_id）
     */
    private Long driverId;

    /**
     * 余额
     */
    private BigDecimal balance;

    /**
     * 更新版本号（乐观锁）
     */
    private Integer updateVersion;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
