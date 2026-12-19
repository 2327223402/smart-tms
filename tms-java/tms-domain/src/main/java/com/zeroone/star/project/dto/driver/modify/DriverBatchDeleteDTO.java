package com.zeroone.star.project.dto.driver.modify;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 描述：批量删除司机数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "批量删除司机数据")
public class DriverBatchDeleteDTO {

    @Schema(description = "司机ID列表", example = "[10001,10002]", defaultValue = "[10001,10002]")
    @NotEmpty(message = "请选择司机")
    @Size(max = 200, message = "一次最多删除200名司机")
    private List<Long> driverIdList;
}
