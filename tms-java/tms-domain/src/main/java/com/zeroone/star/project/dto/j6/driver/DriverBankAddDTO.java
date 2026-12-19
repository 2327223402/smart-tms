package com.zeroone.star.project.dto.j6.driver;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * <p>
 * 描述：司机银行账号添加数据传输对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 穗韬
 * @version 1.0.0
 */
@Schema(description = "司机银行账号添加数据对象")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DriverBankAddDTO {
    /**
     * 司机ID（关联 t_driver.driver_id）
     */
    @Schema(description = "司机id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "司机id不能为空")
    @Positive
    private Long driverId;

    /**
     * 银行类型
     */
    @Schema(description = "银行类型", example = "102100099996", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "银行类型不能为空")
    private String bankType;

    /**
     * 银行名称
     */
    @Schema(description = "银行名称", example = "中国工商银行股份有限公司合肥科大支行", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "银行名称不能为空")
    private String bankName;

    /**
     * 支行名称
     */
    @Schema(description = "支行名称", example = "中国工商银行", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "支行名称不能为空")
    private String bankBranchName;

    /**
     * 开户名
     */
    @Schema(description = "开户名", example = "谢逊", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开户名不能为空")
    private String accountName;

    /**
     * 银行账号
     */
    @Schema(description = "银行账号", example = "6222021705008765432", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "银行账号不能为空")
    private String bankAccount;

    /**
     * 默认状态
     */
    @Schema(description = "默认状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean defaultFlag;

    /**
     * 附件
     */
    @Schema(description = "附件")
    private String bankCardFrontAttachment;
}
