package com.zeroone.star.project.dto.driver.modify;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * <p>
 * 描述：司机档案基础数据对象，字段与 t_driver 表保持一致
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "司机档案基础数据")
public class DriverBaseDTO {

    @Schema(description = "司机姓名", example = "张三", defaultValue = "张三")
    @NotBlank(message = "司机姓名不能为空")
    @Size(max = 100, message = "司机姓名不能超过100个字符")
    private String driverName;

    @Schema(description = "司机手机号", example = "13800138000", defaultValue = "13800138000")
    @NotBlank(message = "司机手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "司机手机号格式不正确")
    private String telephone;

    @Schema(description = "身份证号", example = "410000199001011234")
    @Size(max = 100, message = "身份证号不能超过100个字符")
    private String drivingLicense;

    @Schema(description = "速记码", example = "ZS")
    @Size(max = 100, message = "速记码不能超过100个字符")
    private String shorthandCode;

    @Schema(description = "经营方式：1内管车 2挂靠车 3外派车", example = "1", defaultValue = "1")
    @NotNull(message = "经营方式不能为空")
    @Min(value = 1, message = "经营方式取值错误")
    @Max(value = 3, message = "经营方式取值错误")
    private Integer businessMode;

    @Schema(description = "紧急联系人姓名", example = "李四")
    @Size(max = 100, message = "紧急联系人姓名不能超过100个字符")
    private String emergencyContactName;

    @Schema(description = "紧急联系人手机号", example = "13900139000")
    @Size(max = 100, message = "紧急联系人手机号不能超过100个字符")
    private String emergencyContactPhone;

    @Schema(description = "家庭住址", example = "河南省焦作市高新区")
    @Size(max = 200, message = "家庭住址不能超过200个字符")
    private String homeAddress;

    @Schema(description = "司机照片地址", example = "https://files.example.com/driver/photo.jpg")
    @Size(max = 200, message = "照片地址不能超过200个字符")
    private String photo;

    @Schema(description = "民族", example = "汉族")
    @Size(max = 255, message = "民族不能超过255个字符")
    private String national;

    @Schema(description = "性别：0女 1男", example = "1", defaultValue = "1")
    @Min(value = 0, message = "性别取值错误")
    @Max(value = 1, message = "性别取值错误")
    private Integer gender;

    @Schema(description = "出生日期", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "身份证国徽面图片地址", example = "https://files.example.com/idcard/front.jpg")
    @Size(max = 255, message = "身份证国徽面图片地址不能超过255个字符")
    private String idCardFrontPic;

    @Schema(description = "身份证人像面图片地址", example = "https://files.example.com/idcard/back.jpg")
    @Size(max = 255, message = "身份证人像面图片地址不能超过255个字符")
    private String idCardBackPic;

    @Schema(description = "身份证签发机关", example = "焦作市公安局")
    @Size(max = 255, message = "签发机关不能超过255个字符")
    private String issue;

    @Schema(description = "身份证是否长期有效：false否 true是", example = "false", defaultValue = "false")
    private Boolean idCardEndlessFlag;

    @Schema(description = "身份证有效期开始日期", example = "2020-01-01")
    private LocalDate idCardEffectiveStartDate;

    @Schema(description = "身份证有效期结束日期", example = "2040-01-01")
    private LocalDate idCardEffectiveEndDate;

    @Schema(description = "驾驶证号", example = "410000199001011234")
    @Size(max = 100, message = "驾驶证号不能超过100个字符")
    private String drivingLicenseNo;

    @Schema(description = "驾驶证正本图片地址", example = "https://files.example.com/license/front.jpg")
    @Size(max = 255, message = "驾驶证正本图片地址不能超过255个字符")
    private String drivingLicenseFrontPic;

    @Schema(description = "驾驶证副本图片地址", example = "https://files.example.com/license/back.jpg")
    @Size(max = 255, message = "驾驶证副本图片地址不能超过255个字符")
    private String drivingLicenseBackPic;

    @Schema(description = "首次驾照签发日期", example = "2010-01-01")
    private LocalDate licenseFirstGetDate;

    @Schema(description = "驾驶证有效期自", example = "2020-01-01")
    private LocalDate validPeriodFrom;

    @Schema(description = "驾驶证有效期至", example = "2030-01-01")
    private LocalDate validPeriodTo;

    @Schema(description = "驾驶证是否长期有效：false否 true是", example = "false", defaultValue = "false")
    private Boolean drivingLicenseEndlessFlag;

    @Schema(description = "驾驶证准驾车型", example = "A2")
    @Size(max = 100, message = "准驾车型不能超过100个字符")
    private String vehicleClass;

    @Schema(description = "驾驶证发证机关", example = "焦作市公安局交通警察支队")
    @Size(max = 100, message = "驾驶证发证机关不能超过100个字符")
    private String issuingOrganizations;

    @Schema(description = "从业资格证图片地址", example = "https://files.example.com/qualification.jpg")
    @Size(max = 255, message = "从业资格证图片地址不能超过255个字符")
    private String qualificationCertificatePic;

    @Schema(description = "从业资格证号", example = "41000020260001")
    @Size(max = 255, message = "从业资格证号不能超过255个字符")
    private String qualificationCertificate;

    @Schema(description = "从业资格证有效期自", example = "2026-01-01")
    private LocalDate qualificationCertificateStartDate;

    @Schema(description = "从业资格证有效期至", example = "2032-01-01")
    private LocalDate qualificationCertificateEndDate;

    @Schema(description = "负责人ID", example = "20001")
    private Long managerId;

    @Schema(description = "备注", example = "熟悉省内线路")
    @Size(max = 1000, message = "备注不能超过1000个字符")
    private String remark;
}
