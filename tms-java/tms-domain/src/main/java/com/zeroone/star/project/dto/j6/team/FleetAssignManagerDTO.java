package com.zeroone.star.project.dto.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 批量分配负责人的请求参数。
 * 一次请求把同一名负责人分配给选中的一支或多支车队。
 *
 * @author nono
 * @since 2026-11-16
 * @version 1.0.0
 */
@Getter
@Setter
@Schema(description = "批量分配负责人请求")
public class FleetAssignManagerDTO {

    /** 用户在列表中勾选的车队 ID。可以只选一支，也可以选多支。 */
    @NotEmpty(message = "请至少选择一支车队")
    @Schema(description = "选中的车队 ID 列表", example = "[2, 3]")
    private List<@NotNull @Positive Long> fleetIds;

    /** 用户在弹窗中选中的负责人 ID，对应车队表的 manager_id。 */
    @NotNull(message = "请选择负责人")
    @Positive(message = "负责人 ID 必须大于 0")
    @Schema(description = "要分配的负责人 ID", example = "15")
    private Long managerId;
}