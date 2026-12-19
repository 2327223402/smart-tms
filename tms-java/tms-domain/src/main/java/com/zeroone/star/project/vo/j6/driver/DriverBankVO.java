package com.zeroone.star.project.vo.j6.driver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 描述： 司机银行列表显示数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 穗韬
 * @version 1.0.0
 */
@Schema(description = "司机银行列表显示数据对象")
@Data
public class DriverBankVO {
    /**
     * 司机姓名
     */
    @Schema(description = "司机姓名", example = "谢逊", requiredMode = Schema.RequiredMode.REQUIRED)
    private String driverName;

    /**
     * 银行账号
     */
    @Schema(description = "银行账号", example = "102100099996", requiredMode = Schema.RequiredMode.REQUIRED)
    private String bankAccount;
}
