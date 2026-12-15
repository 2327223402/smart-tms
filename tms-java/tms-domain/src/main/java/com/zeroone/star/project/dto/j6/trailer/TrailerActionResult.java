package com.zeroone.star.project.dto.j6.trailer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 描述：挂车分配数据传输对象
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Schema(description = "挂车分配数据传输对象")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrailerActionResult {

    /**
     * 操作是否成功
     */
    @Schema(description = "操作是否成功")
    private boolean success;

    /**
     * 失败的挂车ID
     */
    @Schema(description = "失败的挂车ID")
    private Long failedTrailerId;

    /**
     * 失败原因
     */
    @Schema(description = "失败原因")
    private String message;

}
