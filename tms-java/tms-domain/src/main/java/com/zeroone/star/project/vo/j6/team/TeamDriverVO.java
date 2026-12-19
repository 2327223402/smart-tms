package com.zeroone.star.project.vo.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 描述：车队司机列表展示对象
 * </p>
 * <p>说明：由 t_fleet_item(item_type=1) 关联 t_driver 查询得到，除司机字段外附带关联主键 fleetItemId。</p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 * @author 等待幸福
 * @version 1.0.0
 */
@Getter
@Setter
@ToString
public class TeamDriverVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 车队司机关联主键ID（t_fleet_item.fleet_item_id）
     */
    @Schema(description = "车队司机关联主键ID")
    private Long fleetItemId;

    /**
     * 司机ID
     */
    @Schema(description = "司机ID")
    private Long driverId;

    /**
     * 企业id
     */
    @Schema(description = "企业ID")
    private Long enterpriseId;

    /**
     * 司机姓名
     */
    @Schema(description = "司机姓名")
    private String driverName;

    /**
     * 司机手机号
     */
    @Schema(description = "司机手机号")
    private String telephone;

    /**
     * 经营方式
     */
    @Schema(description = "经营方式")
    private Integer businessMode;

    /**
     * 速记码
     */
    @Schema(description = "速记码")
    private String shorthandCode;

    /**
     * 身份证号
     */
    @Schema(description = "身份证号")
    private String drivingLicense;

    /**
     * 性别 0：女 1：男
     */
    @Schema(description = "性别 0女 1男")
    private Boolean gender;

    /**
     * 状态 1激活 2禁用
     */
    @Schema(description = "状态 1激活 2禁用")
    private Integer status;

    /**
     * 审核状态 1待审核 2审核通过 3审核驳回
     */
    @Schema(description = "审核状态 1待审核 2审核通过 3审核驳回")
    private Integer auditStatus;

    /**
     * 删除状态
     */
    @Schema(description = "删除状态")
    private Boolean deletedFlag;

    /**
     * 创建人ID
     */
    @Schema(description = "创建人ID")
    private Long createUserId;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    private String createUserName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
