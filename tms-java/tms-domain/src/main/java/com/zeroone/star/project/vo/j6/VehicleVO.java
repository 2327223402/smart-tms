package com.zeroone.star.project.vo.j6;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 车辆列表行VO，字段与「车辆管理」列表列一一对应
 * </p>
 *
 * @author 会走位的土豆雷
 * @since 2026-11-21
 */
@Data
@Schema(description = "车辆列表行信息")
public class VehicleVO {

    @Schema(description = "车辆ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long vehicleId;

    @Schema(description = "车牌号", example = "豫C12345", requiredMode = Schema.RequiredMode.REQUIRED)
    private String vehicleNumber;

    @Schema(description = "审核状态：1待审核 2审核通过 3审核驳回", example = "1")
    private Integer auditStatus;

    @Schema(description = "审核状态名称", example = "待审核")
    private String auditStatusName;

    @Schema(description = "启用状态：0启用 1禁用", example = "0")
    private Integer disabledFlag;

    @Schema(description = "启用状态名称", example = "启用")
    private String disabledFlagName;

    @Schema(description = "车辆类型代码", example = "Q11")
    private String vehicleType;

    @Schema(description = "车辆类型名称", example = "重型半挂牵引车")
    private String vehicleTypeName;

    @Schema(description = "经营方式：1内管 2挂靠 3外派", example = "2")
    private Integer businessMode;

    @Schema(description = "经营方式名称", example = "挂靠")
    private String businessModeName;

    @Schema(description = "关联挂车（托架车号）", example = "1001")
    private Long bracketId;

    @Schema(description = "关联挂车车牌号", example = "豫C8888挂")
    private String bracketNumber;

    @Schema(description = "关联司机ID", example = "1")
    private Long driverId;

    @Schema(description = "关联司机姓名", example = "李四")
    private String driverName;

    @Schema(description = "道路运输证号", example = "豫交运管洛字1234号")
    private String roadTransportCertificateNumber;

    @Schema(description = "道运证有效期结束日期", example = "2027-11-21 10:00:00")
    private LocalDateTime roadTransportCertificateExpireDate;

    @Schema(description = "车审时间（车辆审验到期时间）", example = "2027-11-21 10:00:00")
    private LocalDateTime vehicleAuditExpireDate;

    @Schema(description = "保养到期时间", example = "2027-05-21 10:00:00")
    private LocalDateTime maintenanceExpireDate;

    @Schema(description = "挂靠到期时间", example = "2027-11-21 10:00:00")
    private LocalDateTime relyEnterpriseExpireDate;

    @Schema(description = "所属人性质：1个人 2企业", example = "1")
    private Integer ownerType;

    @Schema(description = "所属人性质名称", example = "个人")
    private String ownerTypeName;

    @Schema(description = "负责人ID", example = "1")
    private Long managerId;

    @Schema(description = "负责人姓名", example = "王五")
    private String managerName;

    @Schema(description = "备注", example = "长期合作车辆")
    private String remark;

    @Schema(description = "创建时间", example = "2026-11-21 10:00:00")
    private LocalDateTime createTime;
}