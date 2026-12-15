package com.zeroone.star.project.dto.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 描述：车队银行卡数据传输对象
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@Data
@Schema(description = "车队银行卡数据传输对象")
public class FleetBankDTO implements Serializable {

    /**
     * 银行卡ID（新增时不传；修改已有银行卡时传）
     */
    @Schema(description = "银行卡ID，修改已有银行卡时传，新增时不传", example = "1")
    @Positive(message = "银行卡ID必须为正数")
    private Long bankId;

    /**
     * 银行类型（业务必填；数据库 bank_type 允许为空，数据库不要求必填可对 @NotBlank进行操作）
     */
    @Schema(description = "银行类型", example = "工商银行")
    @NotBlank(message = "银行类型不能为空")
    @Size(max = 50, message = "银行类型不能超过50个字符")
    private String bankType;

    /**
     * 银行名称（必填）  此处在原型图中没有显示，所以这里把bankName 的值设置为和bankType 一样的值，后续如果有需要再修改
     */
    @Schema(description = "银行名称", example = "中国工商银行")
    @Size(max = 100, message = "银行名称不能超过100个字符")
    private String bankName;

    /**
     * 开户名（必填）
     */
    @Schema(description = "开户名", example = "张三")
    @NotBlank(message = "开户名不能为空")
    @Size(max = 100, message = "开户名不能超过100个字符")
    private String accountName;

    /**
     * 银行账号（必填）
     */
    @Schema(description = "银行账号", example = "6222020000000000000")
    @NotBlank(message = "银行账号不能为空")
    @Size(max = 100, message = "银行账号不能超过100个字符")
    private String bankAccount;

    /**
     * 支行名称（必填）
     */
    @Schema(description = "支行名称", example = "北京中关村支行")
    @NotBlank(message = "支行名称不能为空")
    @Size(max = 100, message = "支行名称不能超过100个字符")
    private String bankBranchName;

    /**
     * 附件URL（可空，数据库 attachment DEFAULT NULL）
     */
    @Schema(description = "附件URL", example = "https://oss.com/bank.jpg")
    @Size(max = 200, message = "附件URL不能超过200个字符")
    private String attachment;

    /**
     * 是否默认账号（可空）
     */
    @Schema(description = "是否默认账号", example = "true")
    private Boolean defaultFlag;
}
