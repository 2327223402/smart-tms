package com.zeroone.star.project.dto.j6.trailer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 描述：挂车修改经营方式数据传输对象
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Schema(description = "挂车修改经营方式数据传输对象")
@Data
public class TrailerBusinessModeDTO {

    @Schema(description = "挂车ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1, 2, 3]")
    @NotEmpty(message = "挂车ID列表不能为空")
    private List<Long> trailerIds;

    @Schema(description = "经营方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "经营方式不能为空")
    private Integer businessMode;
}