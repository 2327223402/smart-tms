package com.zeroone.star.project.vo.j6.team.bind.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 描述：车队车辆显示数据
 * </p>
 * <p>
 * 该对象是车队车辆列表的返回结构，字段来自车队关联表和车辆表，
 * 不直接暴露数据库实体的全部内部字段。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 响宾
 * @version 1.0.0
 */
@Schema(description = "车队车辆显示数据")
@Data
public class TeamVehicleVO {

    /**
     * 车队与车辆关系记录的主键。
     */
    @Schema(description = "车队车辆关系编号", example = "1")
    private Long teamItemId;

    /**
     * 当前车辆所属的车队编号。
     */
    @Schema(description = "车队编号", example = "1")
    private Long teamId;

    /**
     * 车辆主键。
     */
    @Schema(description = "车辆编号", example = "1")
    private Long vehicleId;

    /**
     * 车辆车牌号。
     */
    @Schema(description = "车牌号", example = "沪A12345")
    private String vehicleNumber;

    /**
     * 车牌颜色代码。
     */
    @Schema(description = "车牌颜色代码", example = "1")
    private Integer vehiclePlateColorCode;

    /**
     * 车辆类型代码。
     */
    @Schema(description = "车辆类型代码", example = "H1")
    private String vehicleType;

    /**
     * 车辆所有人。
     */
    @Schema(description = "车辆所有人", example = "上海某某物流有限公司")
    private String owner;

    /**
     * 车辆品牌型号。
     */
    @Schema(description = "品牌型号", example = "解放牌 CA4250")
    private String model;

    /**
     * 车辆审核状态。
     * 1 待审核，2 审核通过，3 审核驳回。
     */
    @Schema(description = "审核状态：1待审核，2审核通过，3审核驳回", example = "2")
    private Integer auditStatus;

    /**
     * 车辆禁用状态。
     * 0 未禁用，1 已禁用。
     */
    @Schema(description = "禁用状态：0未禁用，1已禁用", example = "0")
    private Integer disabledFlag;

    /**
     * 车辆负责人编号。
     */
    @Schema(description = "负责人编号", example = "1")
    private Long managerId;

    /**
     * 车辆加入车队的时间，来源于 {@code t_fleet_item.create_time}。
     */
    @Schema(description = "绑定时间", example = "2026-11-17 10:30:00")
    private LocalDateTime bindTime;
}
