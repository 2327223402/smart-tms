package com.zeroone.star.project.dto.j6.trailer;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 描述：挂车审核数据传输对象
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Schema(description = "挂车审核数据传输对象")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrailerAuditDTO {

    /**
     * 挂车ID列表
     */
    @Schema(description = "挂车ID列表",example = "[1,2,3]",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "挂车ID列表不能为空")
    private List<@Min(value = 1,message = "挂车ID不合法") @NotNull(message = "挂车ID不能为空")Long> trailerIds;


    /**
     * 挂车审核状态
     */
    @Schema(description = "挂车审核状态 审核状态 : 1,未被审核 2, 审核通过  3, 审核驳回",example ="2",allowableValues = {"2","3"},requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "挂车审核状态不能为空")
    @Min(value = 2,message = "审核状态不合法")
    @Max(value = 3,message = "审核状态不合法")
    private Integer trailerAuditStatus;

    @Schema(description = "挂车审核备注",example = "审核通过")
    private String trailerAuditRemark;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间",type = "string",example = "2023-07-07 07:07:07",requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "更新时间不能为空")
    private LocalDateTime updateTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人",example = "张三",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "更新人不能为空")
    private String updateUserName;

    /**
     * 更新人ID
     */
    @Schema(description = "更新人ID",example = "01",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "更新人ID不能为空")
    @Min(value = 1,message = "更新人ID不合法")
    private Long updateUserId;
}
