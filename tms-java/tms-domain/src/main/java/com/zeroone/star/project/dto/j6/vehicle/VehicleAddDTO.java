package com.zeroone.star.project.dto.j6.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 车辆新增DTO
 * </p>
 *
 * @author 会走位的土豆雷
 * @since 2026-11-21
 */
@Data
@Schema(description = "车辆新增对象")
public class VehicleAddDTO {

    @Schema(description = "经营方式：1内管 2挂靠", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "经营方式不能为空")
    private Integer businessMode;

    @Schema(description = "车籍地-省份编码", example = "410000")
    private Integer province;

    @Schema(description = "车籍地-省份名称", example = "河南省")
    private String provinceName;

    @Schema(description = "车籍地-城市编码", example = "410300")
    private Integer city;

    @Schema(description = "车籍地-城市名称", example = "洛阳市")
    private String cityName;

    @Schema(description = "车籍地-区县编码", example = "410311")
    private Integer district;

    @Schema(description = "车籍地-区县名称", example = "洛龙区")
    private String districtName;

    @Schema(description = "绑定挂车（托架车号）", example = "1001")
    private Long bracketId;

    @Schema(description = "负责人ID", example = "1")
    private Long managerId;

    @Schema(description = "备注", example = "长期合作车辆")
    private String remark;

    @Schema(description = "行驶证正本附件地址，多个用逗号分隔", example = "https://xxx/a.jpg")
    private String drivingLicenseAttachment;

    @Schema(description = "行驶证副本附件地址，多个用逗号分隔", example = "https://xxx/b.jpg")
    private String drivingLicenseEctypeAttachment;

    @Schema(description = "车牌号", example = "豫C12345", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "车牌号不能为空")
    private String vehicleNumber;

    @Schema(description = "车牌颜色代码", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "车牌颜色不能为空")
    private Integer vehiclePlateColorCode;

    @Schema(description = "车辆类型代码", example = "Q11", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "车辆类型不能为空")
    private String vehicleType;

    @Schema(description = "机动车登记证书编号", example = "410012345678")
    private String vehicleRegistrationCertificateNo;

    @Schema(description = "车辆识别代码（车架号）", example = "LSVAA123456789012", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "车辆识别代码不能为空")
    private String vin;

    @Schema(description = "发动机号", example = "EA211A12345")
    private String engineNumber;

    @Schema(description = "品牌型号", example = "解放牌CA4250")
    private String model;

    @Schema(description = "发证机关", example = "河南省洛阳市公安局交通警察支队")
    private String issuingOrganizations;

    @Schema(description = "行驶证注册日期", example = "2026-11-21 10:00:00")
    private LocalDateTime registerDate;

    @Schema(description = "行驶证发证日期", example = "2026-11-21 10:00:00")
    private LocalDateTime issueDate;

    @Schema(description = "车辆审验到期时间", example = "2027-11-21 10:00:00")
    private LocalDateTime vehicleAuditExpireDate;

    @Schema(description = "总质量(kg)", example = "4495.00")
    private BigDecimal grossMass;

    @Schema(description = "整备质量(kg)", example = "1500.00")
    private BigDecimal curbWeight;

    @Schema(description = "核定载质量(kg)", example = "2500.00")
    private BigDecimal vehicleTonnage;

    @Schema(description = "准牵引总质量(kg)", example = "12000.00")
    private BigDecimal tractionWeight;

    @Schema(description = "外廓尺寸", example = "11980*2550*3980")
    private String gabarite;

    @Schema(description = "能源类型", example = "柴油")
    private String vehicleEnergyType;

    @Schema(description = "所属人", example = "张三")
    private String owner;

    @Schema(description = "所属人性质：1个人 2企业", example = "1")
    private Integer ownerType;

    @Schema(description = "使用性质", example = "货运")
    private String nature;

    @Schema(description = "行驶证档案编号", example = "410300000001")
    private String licenseNo;

    @Schema(description = "道路运输证附件地址，多个用逗号分隔", example = "https://xxx/c.jpg")
    private String roadTransportCertificateAttachment;

    @Schema(description = "道路运输证号", example = "豫交运管洛字1234号")
    private String roadTransportCertificateNumber;

    @Schema(description = "道路运输经营许可证号", example = "410300001234")
    private String roadTransportBusinessLicenseNumber;

    @Schema(description = "道运证有效期开始日期", example = "2026-11-21 10:00:00")
    private LocalDateTime roadTransportCertificateStartDate;

    @Schema(description = "道运证有效期结束日期", example = "2027-11-21 10:00:00")
    private LocalDateTime roadTransportCertificateExpireDate;

    @Schema(description = "挂靠企业名称", example = "洛阳某某运输有限公司")
    private String relyEnterpriseName;

    @Schema(description = "挂靠协议附件地址，多个用逗号分隔", example = "https://xxx/d.jpg")
    private String relyEnterpriseAttachment;

    @Schema(description = "挂靠协议到期时间", example = "2027-11-21 10:00:00")
    private LocalDateTime relyEnterpriseExpireDate;

    @Schema(description = "车主（收款人）姓名", example = "张三")
    private String receiveUserName;

    @Schema(description = "车主银行", example = "中国农业银行")
    private String receiveBankName;

    @Schema(description = "车主银行账号", example = "6228480123456789012")
    private String receiveBankNo;
}