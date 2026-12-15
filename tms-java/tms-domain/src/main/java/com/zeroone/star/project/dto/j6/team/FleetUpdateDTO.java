package com.zeroone.star.project.dto.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 描述：修改车队数据传输对象
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修改车队数据传输对象")
public class FleetUpdateDTO extends FleetAddDTO {

    /**
     * 车队ID（必填）
     */
    @Schema(description = "车队ID", example = "1")
    @NotNull(message = "车队ID不能为空")
    @Positive(message = "车队ID必须为正数")
    private Long fleetId;


    /*
     * 乐观锁版本号（必填，修改时传当前版本号）如果需要添加此字段需要在数据库中添加version字段

    @Schema(description = "乐观锁版本号", example = "0")
    @NotNull(message = "版本号不能为空")
    private Integer version;
    */
}
