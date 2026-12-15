package com.zeroone.star.affairs.vehicle.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 车辆表
 * </p>
 *
 * @author Guuuy
 * @since 2026-11-16
 */
@Getter
@Setter
@ToString
@TableName("t_vehicle")
public class TVehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 车辆ID
     */
    @TableId("vehicle_id")
    private Long vehicleId;

    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 经营方式
     */
    private Integer businessMode;

    /**
     * 速记码
     */
    private String shorthand;

    /**
     * 车牌号
     */
    private String vehicleNumber;

    private Integer province;

    private String provinceName;

    private Integer city;

    private String cityName;

    /**
     * 车籍地地区编码
     */
    private Integer district;

    /**
     * 车籍地地区名称
     */
    private String districtName;

    /**
     * 车牌颜色代码
     */
    private Integer vehiclePlateColorCode;

    /**
     * 车辆类型代码
     */
    private String vehicleType;

    /**
     * 总质量
     */
    private BigDecimal grossMass;

    /**
     * 核定载质量
     */
    private BigDecimal vehicleTonnage;

    /**
     * 整备质量
     */
    private BigDecimal curbWeight;

    /**
     * 准牵引质量
     */
    private BigDecimal tractionWeight;

    /**
     * 外廓尺寸
     */
    private String gabarite;

    /**
     * 所属人
     */
    private String owner;

    /**
     * 所属人性质
     */
    private Integer ownerType;

    /**
     * 车辆识别代码
     */
    private String vin;

    /**
     * 车辆行驶证档案编号
     */
    private String licenseNo;

    /**
     * 使用性质
     */
    private String nature;

    /**
     * 发动机号
     */
    private String engineNumber;

    /**
     * 机动车登记证书编号
     */
    private String vehicleRegistrationCertificateNo;

    /**
     * 车辆能源类型
     */
    private String vehicleEnergyType;

    /**
     * 托架车号
     */
    private Long bracketId;

    /**
     * 行驶证附件
     */
    private String drivingLicenseAttachment;

    /**
     * 发证机关
     */
    private String issuingOrganizations;

    /**
     * 行驶证注册日期
     */
    private LocalDateTime registerDate;

    /**
     * 行驶证发证日期
     */
    private LocalDateTime issueDate;

    /**
     * 行驶证到期日期
     */
    private LocalDateTime expireDate;

    /**
     * 副本附件
     */
    private String drivingLicenseEctypeAttachment;

    /**
     * 道路运输证号
     */
    private String roadTransportCertificateNumber;

    /**
     * 道路运输证附件
     */
    private String roadTransportCertificateAttachment;

    /**
     * 道路运输经营许可证号
     */
    private String roadTransportBusinessLicenseNumber;

    /**
     * 道路运输证到期时间
     */
    private LocalDateTime roadTransportCertificateExpireDate;

    /**
     * 道运证有效期开始日期
     */
    private LocalDateTime roadTransportCertificateStartDate;

    /**
     * 车辆审验到期时间
     */
    private LocalDateTime vehicleAuditExpireDate;

    /**
     * 挂靠企业名称
     */
    private String relyEnterpriseName;

    /**
     * 挂靠企业协议附件
     */
    private String relyEnterpriseAttachment;

    /**
     * 挂靠到期时间
     */
    private LocalDateTime relyEnterpriseExpireDate;

    /**
     * 挂靠企业营业执照-附件
     */
    private String relyEnterpriseBusinessLicenseAttachment;

    /**
     * 挂靠企业营业统一社会信用代码
     */
    private String relyEnterpriseUnifiedSocialCreditCode;

    /**
     * 挂靠企业-道路运输经营许可证号
     */
    private String relyEnterpriseRoadTransportBusinessLicenseNumber;

    /**
     * 挂靠企业-道路运输经营许可证附件
     */
    private String relyEnterpriseRoadTransportBusinessLicenseAttachment;

    /**
     * 挂靠企业-道路运输经营许可证-发证日期
     */
    private LocalDateTime relyEnterpriseRoadTransportBusinessLicenseIssueDate;

    /**
     * 挂靠企业-道路运输经营许可证-结束日期
     */
    private LocalDateTime relyEnterpriseRoadTransportBusinessLicenseExpireDate;

    /**
     * 负责人ID
     */
    private Long managerId;

    /**
     * 品牌型号
     */
    private String model;

    /**
     * 收款人姓名
     */
    private String receiveUserName;

    /**
     * 收款人银行
     */
    private String receiveBankName;

    /**
     * 收款人银行账号
     */
    private String receiveBankNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 审核状态 1待审核  2审核通过  3审核驳回
     */
    private Integer auditStatus;

    /**
     * 禁用状态：0没禁用，1禁用
     */
    private Integer disabledFlag;

    /**
     * 删除状态
     */
    private Boolean deletedFlag;

    /**
     * 创建人ID
     */
    private Long createUserId;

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

    private String updateUserName;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
