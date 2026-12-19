package com.zeroone.star.project.dto.driver.modify;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * <p>
 * 描述：修改司机经营方式数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "修改司机经营方式数据")
public class DriverBusinessModeDTO {

    @Schema(description = "司机ID", example = "10001", defaultValue = "10001")
    @NotNull(message = "司机ID不能为空")
    private Long driverId;

    @Schema(description = "经营方式：1内管车 2挂靠车 3外派车", example = "2", defaultValue = "2")
    @NotNull(message = "经营方式不能为空")
    @Min(value = 1, message = "经营方式取值错误")
    @Max(value = 3, message = "经营方式取值错误")
    private Integer businessMode;
}
