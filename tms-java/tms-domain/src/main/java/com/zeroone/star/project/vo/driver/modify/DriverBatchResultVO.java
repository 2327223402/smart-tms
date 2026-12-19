package com.zeroone.star.project.vo.driver.modify;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 描述：司机批量操作响应数据
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "司机批量操作响应")
public class DriverBatchResultVO {

    @Schema(description = "成功条数", example = "2")
    private Integer successCount;

    @Schema(description = "失败条数", example = "0")
    private Integer failCount;

    @Schema(description = "操作结果", example = "操作成功")
    private String message;
}
