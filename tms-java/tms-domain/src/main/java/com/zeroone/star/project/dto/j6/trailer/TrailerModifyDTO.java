package com.zeroone.star.project.dto.j6.trailer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 描述：挂车修改数据传输对象
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Schema(description = "挂车修改数据传输对象")
@Data
@EqualsAndHashCode(callSuper = true)
public class TrailerModifyDTO extends TrailerAddDTO {

    @Schema(description = "挂车ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "挂车ID不能为空")
    private Long trailerId;
}