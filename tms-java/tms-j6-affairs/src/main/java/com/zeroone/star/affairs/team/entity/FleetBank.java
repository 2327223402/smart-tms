package com.zeroone.star.affairs.team.entity;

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
 * 车队银行账号 DO，对应数据表 t_fleet_bank
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 糖鱼条.
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_fleet_bank")
public class FleetBank implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "bank_id", type = IdType.INPUT)
    private Long bankId;

    /**
     * 车队ID（关联 t_fleet.fleet_id）
     */
    private Long fleetId;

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
    private String attachment;

    /**
     * 默认状态
     */
    private Boolean defaultFlag;

    /**
     * 删除状态
     */
    private Boolean deletedFlag;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
