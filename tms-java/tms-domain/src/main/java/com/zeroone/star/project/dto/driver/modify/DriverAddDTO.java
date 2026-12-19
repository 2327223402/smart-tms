package com.zeroone.star.project.dto.driver.modify;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * <p>
 * 描述：新增司机数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "新增司机数据")
public class DriverAddDTO extends DriverBaseDTO {

    @Schema(description = "关联车辆ID列表，可为空", example = "[30001,30002]")
    @Size(max = 50, message = "关联车辆最多50辆")
    private List<Long> vehicleIdList;
}
