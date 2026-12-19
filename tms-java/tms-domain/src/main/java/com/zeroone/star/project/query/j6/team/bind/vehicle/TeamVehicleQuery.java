package com.zeroone.star.project.query.j6.team.bind.vehicle;

import com.zeroone.star.project.query.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <p>
 * 描述：车队车辆分页查询条件
 * </p>
 * <p>
 * 用于车队车辆列表页面，所有查询均限定在指定车队内，
 * 其余字段作为可选筛选条件使用。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Schema(description = "车队车辆分页查询条件")
@Getter
@Setter
@ToString(callSuper = true)
public class TeamVehicleQuery extends PageQuery {

    /**
     * 要查询的车队编号，该条件必填。
     */
    @Schema(description = "车队编号", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "车队编号不能为空")
    @Positive(message = "车队编号必须大于0")
    private Long teamId;

    /**
     * 车牌号模糊查询条件。
     * 为空时不参与筛选。
     */
    @Schema(description = "车牌号", example = "沪A12345")
    private String vehicleNumber;

    /**
     * 车辆类型代码，采用精确匹配。
     * 为空时不参与筛选。
     */
    @Schema(description = "车辆类型代码", example = "H1")
    private String vehicleType;

    /**
     * 车辆审核状态。
     * 1 待审核，2 审核通过，3 审核驳回；为空时不参与筛选。
     */
    @Schema(description = "审核状态：1待审核，2审核通过，3审核驳回", example = "2")
    private Integer auditStatus;

    /**
     * 车辆禁用状态。
     * 0 未禁用，1 已禁用；为空时不参与筛选。
     */
    @Schema(description = "禁用状态：0未禁用，1已禁用", example = "0")
    private Integer disabledFlag;
}
