package com.zeroone.star.project.dto.j6.vehicle;

import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class VehicleExcelDTO {

    @ExcelProperty("车牌号")
    private String vehicleNumber;

    @ExcelProperty("审核状态")
    private String auditStatus;

    @ExcelProperty("状态")
    private String disabledFlag;

    @ExcelProperty("所属企业名称")
    private String enterpriseName;

    @ExcelProperty("速记码")
    private String shorthand;

    @ExcelProperty("车辆类型")
    private String vehicleType;

    @ExcelProperty("经营方式")
    private String  businessMode;

    @ExcelProperty("关联挂车")
    private String bracketNumber;

    @ExcelProperty("关联司机")
    private String driverNames;

    @ExcelProperty("道路运输证号")
    private String roadTransportCertificateNumber;

    @ExcelProperty("道路运输证有效期结束时间")
    private LocalDateTime roadTransportCertificateExpireDate;

    @ExcelProperty("车审时间")
    private LocalDateTime vehicleAuditExpireDate;

    @ExcelProperty("挂靠到期时间")
    private LocalDateTime relyEnterpriseExpireDate;

    @ExcelProperty("创建人")
    private String createUserName;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @ExcelProperty("备注")
    private String remark;

}
