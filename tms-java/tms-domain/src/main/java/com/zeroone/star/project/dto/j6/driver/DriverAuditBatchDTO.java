package com.zeroone.star.project.dto.j6.driver;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * <p>
 * 描述：
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 穗韬
 * @version 1.0.0
 */
@Schema(description = "司机批量审核数据对象")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DriverAuditBatchDTO {
    /**
     * 审核驳回
     */
    private static final int AUDIT_STATUS_REJECT = 3;

    /**
     * 司机ID集合
     */
    @Schema(description = "司机ID集合", example = "[1,2,3]", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "司机ID集合不能为空")
    private List<Long> driverIds;
    /**
     * 审核状态：2审核通过 3审核驳回
     */
    @Schema(description = "审核状态：2审核通过 3审核驳回", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审核状态不能为空")
    @Min(value = 2, message = "审核状态不合法，只能是2（审核通过）或3（审核驳回）")
    @Max(value = 3, message = "审核状态不合法，只能是2（审核通过）或3（审核驳回）")
    private Integer auditStatus;
    /**
     * 审核备注
     */
    @Schema(description = "审核备注", example = "信息无误")
    private String auditRemark;

    /**
     * 审核驳回（auditStatus=3）时必须填写审核备注，避免驳回原因缺失。
     * <p>该方法是 Bean Validation 的属性约束，不参与 JSON 序列化与接口文档展示。</p>
     *
     * @return 非驳回场景或已填写备注时返回 true
     */
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "审核驳回时必须填写审核备注")
    public boolean isAuditRemarkValid() {
        if (auditStatus == null || auditStatus != AUDIT_STATUS_REJECT) {
            return true;
        }
        return auditRemark != null && !auditRemark.isBlank();
    }
}
