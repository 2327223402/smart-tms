package com.zeroone.star.project.dto.j6.driver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 描述：司机列表行/详情数据对象，列表列与参考系统司机管理表格一致，详情含完整档案字段
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "司机列表/详情数据")
public class DriverDTO {

    @Schema(description = "司机ID", example = "10001")
    private Long driverId;

    @Schema(description = "企业ID", example = "1")
    private Long enterpriseId;

    @Schema(description = "司机姓名", example = "张三")
    private String driverName;

    @Schema(description = "司机手机号", example = "13800138000")
    private String telephone;

    @Schema(description = "经营方式：1内管车 2挂靠车 3外派车", example = "1")
    private Integer businessMode;

    @Schema(description = "经营方式名称", example = "内管车")
    private String businessModeName;

    @Schema(description = "关联车辆ID列表", example = "[30001,30002]")
    private List<Long> vehicleIds;

    @Schema(description = "关联车辆车牌号列表", example = "[\"豫C12345\"]")
    private List<String> vehicleNumbers;

    @Schema(description = "关联车辆数量", example = "1")
    private Integer vehicleCount;

    @Schema(description = "身份证号（对应 t_driver.driving_license）", example = "410000199001011234")
    private String idCardNo;

    @Schema(description = "身份证有效期开始日期", example = "2020-01-01")
    private LocalDate idCardEffectiveStartDate;

    @Schema(description = "身份证有效期结束日期", example = "2040-01-01")
    private LocalDate idCardEffectiveEndDate;

    @Schema(description = "身份证是否长期有效", example = "false")
    private Boolean idCardEndlessFlag;

    @Schema(description = "身份证到期状态：false未到期 true已到期", example = "false")
    private Boolean idCardLicenseStatus;

    @Schema(description = "审核状态：1待审核 2审核通过 3审核驳回", example = "1")
    private Integer auditStatus;

    @Schema(description = "审核状态名称", example = "待审核")
    private String auditStatusName;

    @Schema(description = "审核备注", example = "信息无误")
    private String auditRemark;

    @Schema(description = "状态：1启用 2禁用", example = "1")
    private Integer status;

    @Schema(description = "状态名称", example = "启用")
    private String statusName;

    @Schema(description = "创建人ID", example = "20001")
    private Long createUserId;

    @Schema(description = "创建人名称", example = "王五")
    private String createUserName;

    @Schema(description = "创建人类型", example = "1")
    private Integer createUserType;

    @Schema(description = "创建人类型描述", example = "员工")
    private String createUserTypeDesc;

    @Schema(description = "创建时间", example = "2026-11-27 10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-11-27 10:00:00")
    private LocalDateTime updateTime;

    @Schema(description = "司机照片地址", example = "https://files.example.com/driver/photo.jpg")
    private String photo;

    @Schema(description = "性别：0女 1男", example = "1")
    private Integer gender;

    @Schema(description = "出生日期", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "民族", example = "汉族")
    private String national;

    @Schema(description = "速记码", example = "ZS")
    private String shorthandCode;

    @Schema(description = "家庭住址", example = "河南省焦作市高新区")
    private String homeAddress;

    @Schema(description = "紧急联系人姓名", example = "李四")
    private String emergencyContactName;

    @Schema(description = "紧急联系人手机号", example = "13900139000")
    private String emergencyContactPhone;

    @Schema(description = "身份证国徽面图片地址（front 存国徽面、back 存人像面，与表结构保持一致）")
    private String idCardFrontPic;

    @Schema(description = "身份证人像面图片地址")
    private String idCardBackPic;

    @Schema(description = "身份证签发机关", example = "焦作市公安局")
    private String issue;

    @Schema(description = "驾驶证号", example = "410000199001011234")
    private String drivingLicenseNo;

    @Schema(description = "驾驶证正本图片地址")
    private String drivingLicenseFrontPic;

    @Schema(description = "驾驶证副本图片地址")
    private String drivingLicenseBackPic;

    @Schema(description = "首次驾照签发日期", example = "2010-01-01")
    private LocalDate licenseFirstGetDate;

    @Schema(description = "驾驶证有效期自", example = "2020-01-01")
    private LocalDate validPeriodFrom;

    @Schema(description = "驾驶证有效期至", example = "2030-01-01")
    private LocalDate validPeriodTo;

    @Schema(description = "驾驶证是否长期有效", example = "false")
    private Boolean drivingLicenseEndlessFlag;

    @Schema(description = "驾驶证准驾车型", example = "A2")
    private String vehicleClass;

    @Schema(description = "驾驶证发证机关", example = "焦作市公安局交通警察支队")
    private String issuingOrganizations;

    @Schema(description = "从业资格证图片地址")
    private String qualificationCertificatePic;

    @Schema(description = "从业资格证号", example = "41000020260001")
    private String qualificationCertificate;

    @Schema(description = "从业资格证有效期自", example = "2026-01-01")
    private LocalDate qualificationCertificateStartDate;

    @Schema(description = "从业资格证有效期至", example = "2032-01-01")
    private LocalDate qualificationCertificateEndDate;

    @Schema(description = "负责人ID", example = "20001")
    private Long managerId;

    @Schema(description = "负责人名称", example = "王五")
    private String managerName;

    @Schema(description = "备注", example = "熟悉省内线路")
    private String remark;
}
