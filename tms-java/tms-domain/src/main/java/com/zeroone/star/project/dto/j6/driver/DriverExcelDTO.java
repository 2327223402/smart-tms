package com.zeroone.star.project.dto.j6.driver;

import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

/**
 * <p>
 * 描述：司机导出 Excel 对象，列与参考系统司机列表字段一一对应
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Data
public class DriverExcelDTO {

    @ExcelProperty("姓名")
    private String driverName;

    @ExcelProperty("电话")
    private String telephone;

    @ExcelProperty("经营方式")
    private String businessModeName;

    @ExcelProperty("关联车辆")
    private String vehicleNumbers;

    @ExcelProperty("身份证号")
    private String idCardNo;

    @ExcelProperty("身份证有效期")
    private String idCardEffectivePeriod;

    @ExcelProperty("审核状态")
    private String auditStatusName;

    @ExcelProperty("状态")
    private String statusName;

    @ExcelProperty("创建人类型")
    private String createUserTypeDesc;

    @ExcelProperty("创建人")
    private String createUserName;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}