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
 * 司机企业关联表 DO，对应数据表 t_driver_enterprise
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author Serendipity
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_driver_enterprise")
public class DriverEnterprise implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID（主键）
     */
    @TableId(value = "driver_enterprise_id", type = IdType.INPUT)
    private Long driverEnterpriseId;

    /**
     * 司机ID（关联 t_driver.driver_id）
     */
    private Long driverId;

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 经营方式
     */
    private Integer businessMode;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
