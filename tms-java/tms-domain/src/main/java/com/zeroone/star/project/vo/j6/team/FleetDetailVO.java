package com.zeroone.star.project.vo.j6.team;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 单个车队的详情响应模型，用于详情页展示和编辑表单回填。
 *
 * @author nono
 * @since 2026-11-16
 * @version 1.0.0
 */
@Getter
@Setter
@Schema(description = "车队详情")
public class FleetDetailVO {

    /** 车队唯一编号，与列表返回的 fleetId 一致。 */
    @Schema(description = "车队 ID", example = "2")
    private Long fleetId;

    /** 详情页顶部显示的车队名称。 */
    @Schema(description = "车队名称", example = "测试车队")
    private String fleetName;

    /** 车队速记码，可用于编辑表单回填。 */
    @Schema(description = "速记码", example = "TEST02")
    private String shorthandCode;

    /** 车队长姓名，对应详情页中的「车队长」。 */
    @Schema(description = "车队长姓名", example = "张三")
    private String captainName;

    /** 车队长联系方式。原值只在有相应权限时返回。 */
    @Schema(description = "车队长联系方式")
    private String captainPhone;

    /** 车队长身份证号。原值只在有相应权限时返回。 */
    @Schema(description = "车队长身份证号")
    private String captainIdCard;

    /** 身份证国徽面的图片引用，对应 captain_id_card_front_pic。 */
    @Schema(description = "身份证国徽面图片引用")
    private String captainIdCardFrontPic;

    /** 身份证人像面的图片引用，对应 captain_id_card_back_pic。 */
    @Schema(description = "身份证人像面图片引用")
    private String captainIdCardBackPic;

    /** 当前负责人的编号，前端可用它选中对应人员。 */
    @Schema(description = "负责人 ID", example = "15")
    private Long managerId;

    /** 当前负责人的姓名，供详情页展示。 */
    @Schema(description = "负责人姓名", example = "李四")
    private String managerName;

    /** 车队备注，可用于编辑表单回填。 */
    @Schema(description = "备注", example = "示例车队")
    private String remark;

    /** 审核状态编码，前端据此显示状态。 */
    @Schema(description = "审核状态：1 待审核，2 审核通过，3 审核驳回", example = "2")
    private Integer auditStatus;

    /** 创建这条车队记录的人员名称。 */
    @Schema(description = "创建人", example = "测试员")
    private String createUserName;

    /** 车队记录的创建时间，精确到秒。 */
    @Schema(description = "创建时间", example = "2026-11-14T19:50:54")
    private LocalDateTime createTime;
}