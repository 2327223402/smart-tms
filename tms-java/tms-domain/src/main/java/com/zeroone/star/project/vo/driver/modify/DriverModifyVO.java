package com.zeroone.star.project.vo.driver.modify;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 描述：司机新增/修改响应数据
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@Schema(description = "司机新增/修改响应")
public class DriverModifyVO {

    @Schema(description = "司机ID", example = "10001")
    private Long driverId;

    @Schema(description = "司机姓名", example = "张三")
    private String driverName;

    @Schema(description = "操作结果", example = "新增成功")
    private String message;
}
