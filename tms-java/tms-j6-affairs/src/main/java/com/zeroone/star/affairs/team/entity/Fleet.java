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
 * 车队表 DO，对应数据表 t_fleet
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author yī / 糖鱼条. / 😎😂 / 等待幸福
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_fleet")
public class Fleet implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 车队ID（主键）
     * <p>
     * t_fleet.fleet_id 无自增，新增车队时由 MyBatis-Plus 按雪花算法生成，
     * 因此主键策略必须是 ASSIGN_ID（原为 INPUT 会导致插入主键为空）。
     * </p>
     */
    @TableId(value = "fleet_id", type = IdType.ASSIGN_ID)
    private Long fleetId;

    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 速记码
     */
    private String shorthandCode;

    /**
     * 车队名称
     */
    private String fleetName;

    /**
     * 车队长名称
     */
    private String captainName;

    /**
     * 车队长联系方式
     */
    private String captainPhone;

    /**
     * 车队长身份证号
     */
    private String captainIdCard;

    /**
     * 身份证 国徽面
     */
    private String captainIdCardFrontPic;

    /**
     * 身份证 人像面
     */
    private String captainIdCardBackPic;

    /**
     * 省份
     */
    private String province;

    /**
     * 省份名称
     */
    private String provinceName;

    /**
     * 市
     */
    private String city;

    /**
     * 城市名称
     */
    private String cityName;

    /**
     * 区县
     */
    private String district;

    /**
     * 区县名称
     */
    private String districtName;

    /**
     * 负责人ID（关联 t_employee.employee_id）
     */
    private Long managerId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 审核状态 1待审核 2审核通过 3审核驳回
     */
    private Integer auditStatus;

    /**
     * 审核备注
     */
    private String auditRemark;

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
     * 更新人ID
     */
    private Long updateUserId;

    /**
     * 更新人名称
     */
    private String updateUserName;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
