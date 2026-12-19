package com.zeroone.star.affairs.trailer.entity;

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
 * 托架（挂车）表 DO，对应数据表 t_bracket
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 岛
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
@TableName("t_bracket")
public class Bracket implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 托架ID（主键）
     */
    @TableId(value = "bracket_id", type = IdType.INPUT)
    private Long bracketId;

    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 经营方式
     */
    private Integer businessMode;

    /**
     * 托架号
     */
    private String bracketNo;

    /**
     * 负责人（关联 t_employee.employee_id）
     */
    private Long managerId;

    /**
     * 速记码
     */
    private String shorthandCode;

    /**
     * 重量
     */
    private BigDecimal weight;

    /**
     * 载重
     */
    private BigDecimal tonnage;

    /**
     * 型号
     */
    private String type;

    /**
     * 使用性质
     */
    private String nature;

    /**
     * 行驶证照片
     */
    private String drivingLicensePic;

    /**
     * 行驶证附件
     */
    private String drivingLicenseAttachment;

    /**
     * 发证机关
     */
    private String issuingOrganizations;

    /**
     * 注册日期
     */
    private LocalDateTime registerTime;

    /**
     * 发证日期
     */
    private LocalDateTime issueTime;

    /**
     * 到期日期
     */
    private LocalDateTime expireTime;

    /**
     * 行驶证副本
     */
    private String drivingLicenseEctypePic;

    /**
     * 行驶证副本附件
     */
    private String drivingLicenseEctypeAttachment;

    /**
     * 审核状态 1待审核 2审核通过 3驳回
     */
    private Integer auditStatus;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 所属人
     */
    private String owner;

    /**
     * 所属人性质
     */
    private Integer ownerType;

    /**
     * 住址
     */
    private String address;

    /**
     * 车辆识别代码
     */
    private String vin;

    /**
     * 车牌颜色代码
     */
    private Integer plateColorCode;

    /**
     * 备注
     */
    private String remark;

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
