package com.zeroone.star.project.dto.bracket;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 描述：挂车导出 Excel 的行数据
 * @ExcelProperty 的 value 就是 Excel 表头
 */
@Data
@Schema(description = "挂车导出数据")
public class BracketExportVO implements Serializable {

    @ExcelProperty("挂车车牌号")
    @Schema(description = "挂车车牌号", example = "C**31")
    private String bracketNo;

    @ExcelProperty("车辆型号")
    @Schema(description = "车牌型号", example = "重型集装箱半挂车")
    private String type;

    @ExcelProperty("经营方式")
    @Schema(description = "经营方式", example = "内管")
    private String businessModeDesc;

    @ExcelProperty("重量（kg)")
    @Schema(description = "重量",example = "445.00")
    private BigDecimal weight;

    @ExcelProperty("载重（kg）")
    @Schema(description = "载重", example = "123.00")
    private BigDecimal tonnage;

    @ExcelProperty("审核状态")
    @Schema(description = "审核状态", example = "审核通过")
    private String audiStatusDesc;

    @ExcelProperty("负责人")
    @Schema(description = "负责人ID", example = "12")
    private Long managerId;

    @ExcelProperty("创建人")
    @Schema(description = "创建人", example = "智运")
    private String createUserName;

    @ExcelProperty("创建时间")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
