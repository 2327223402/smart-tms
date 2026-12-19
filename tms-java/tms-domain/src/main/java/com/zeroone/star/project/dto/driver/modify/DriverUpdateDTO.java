package com.zeroone.star.project.dto.driver.modify;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 描述：修改司机数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修改司机数据")
public class DriverUpdateDTO extends DriverAddDTO {

    @Schema(description = "司机ID", example = "10001", defaultValue = "10001")
    @NotNull(message = "司机ID不能为空")
    private Long driverId;
}
